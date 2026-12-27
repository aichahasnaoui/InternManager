package com.internmanager.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.internmanager.dao.*;
import com.internmanager.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Assistant IA d'InternManager.
 * - Avec une cle API (Gemini, Groq, Ollama, Claude... voir application.properties) : appelle le modele.
 * - Sans cle : repli sur des heuristiques locales, l'application reste 100% fonctionnelle.
 */
@Service
public class AiService {

    public record Reponse(String texte, boolean ia) {}
    public record Match(Etudiant etudiant, int score, List<String> motsCommuns) {
        // Accesseurs JavaBeans nécessaires pour l'accès aux propriétés depuis JSP/EL.
        public Etudiant getEtudiant() { return etudiant; }
        public int getScore() { return score; }
        public List<String> getMotsCommuns() { return motsCommuns; }
    }

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    @Value("${ai.provider:gemini}") private String provider;
    @Value("${ai.api-key:}") private String apiKey;
    @Value("${ai.model:}") private String model;
    @Value("${ai.url:}") private String url;

    public AiService(EtudiantRepository etudiants, EntrepriseRepository entreprises, StageRepository stages) {
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    public boolean isConfigured() {
        return "ollama".equalsIgnoreCase(provider) || (apiKey != null && !apiKey.isBlank());
    }

    public String getProviderLabel() {
        return switch (provider.toLowerCase()) {
            case "gemini" -> "Gemini";
            case "groq" -> "Groq";
            case "ollama" -> "Ollama (local)";
            case "anthropic" -> "Claude";
            default -> provider;
        };
    }

    // ------------------------------------------------------------------ appel LLM
    private String appeler(String system, String user) {
        if (!isConfigured()) return null;
        try {
            String p = provider.toLowerCase();
            HttpRequest.Builder rb;
            Map<String, Object> body = new LinkedHashMap<>();
            switch (p) {
                case "gemini" -> {
                    String m = model.isBlank() ? "gemini-2.5-flash" : model;
                    String u = url.isBlank() ? "https://generativelanguage.googleapis.com/v1beta/models/" + m + ":generateContent" : url;
                    body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", system))));
                    body.put("contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", user)))));
                    body.put("generationConfig", Map.of("maxOutputTokens", 1200));
                    rb = HttpRequest.newBuilder(URI.create(u)).header("x-goog-api-key", apiKey);
                }
                case "anthropic" -> {
                    String u = url.isBlank() ? "https://api.anthropic.com/v1/messages" : url;
                    body.put("model", model.isBlank() ? "claude-sonnet-4-5" : model);
                    body.put("max_tokens", 1200);
                    body.put("system", system);
                    body.put("messages", List.of(Map.of("role", "user", "content", user)));
                    rb = HttpRequest.newBuilder(URI.create(u)).header("x-api-key", apiKey).header("anthropic-version", "2023-06-01");
                }
                default -> { // groq, ollama, openrouter, mistral... : API compatible OpenAI
                    String u = !url.isBlank() ? url : switch (p) {
                        case "ollama" -> "http://localhost:11434/v1/chat/completions";
                        case "openrouter" -> "https://openrouter.ai/api/v1/chat/completions";
                        default -> "https://api.groq.com/openai/v1/chat/completions";
                    };
                    String m = !model.isBlank() ? model : switch (p) {
                        case "ollama" -> "llama3.2";
                        case "openrouter" -> "meta-llama/llama-3.3-70b-instruct:free";
                        default -> "llama-3.3-70b-versatile";
                    };
                    body.put("model", m);
                    body.put("max_tokens", 1200);
                    body.put("messages", List.of(Map.of("role", "system", "content", system), Map.of("role", "user", "content", user)));
                    rb = HttpRequest.newBuilder(URI.create(u));
                    if (!apiKey.isBlank()) rb.header("Authorization", "Bearer " + apiKey);
                }
            }
            HttpRequest req = rb.timeout(Duration.ofSeconds(60)).header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body))).build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                System.err.println("[AI] " + provider + " a repondu " + resp.statusCode() + " : " + resp.body());
                return null; // repli hors-ligne
            }
            JsonNode root = mapper.readTree(resp.body());
            String texte = switch (p) {
                case "gemini" -> root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText(null);
                case "anthropic" -> root.path("content").path(0).path("text").asText(null);
                default -> root.path("choices").path(0).path("message").path("content").asText(null);
            };
            return (texte == null || texte.isBlank()) ? null : texte;
        } catch (Exception e) {
            System.err.println("[AI] erreur d'appel " + provider + " : " + e);
            return null; // repli hors-ligne
        }
    }

    private static final String SYSTEM = "Tu es l'assistant IA d'InternManager, une application universitaire de gestion " +
            "des stages en entreprise. Reponds en francais, de maniere concise, professionnelle et concrete.";

    // ------------------------------------------------------------------ 1. Idees de sujets
    public Reponse suggererSujets(String secteur, String competences, int nombre) {
        String prompt = "Propose " + nombre + " sujets de stage de fin d'etudes pour une entreprise du secteur \"" + secteur +
                "\" pour un etudiant ayant les competences : " + competences + ". " +
                "Pour chaque sujet : un titre, une description en 2 phrases et la duree conseillee. Format liste numerotee.";
        String r = appeler(SYSTEM, prompt);
        if (r != null) return new Reponse(r, true);

        StringBuilder sb = new StringBuilder("(Mode hors-ligne : suggestions générées localement)\n\n");
        String[] gabarits = {
                "Conception et développement d'une application web de gestion pour le secteur %s",
                "Mise en place d'un tableau de bord décisionnel (BI) pour une entreprise du secteur %s",
                "Automatisation des processus métier du secteur %s avec des outils low-code et des API",
                "Analyse de données et modèle prédictif appliqués au secteur %s",
                "Audit de sécurité et amélioration de l'infrastructure SI dans le secteur %s",
                "Développement d'une application mobile client pour le secteur %s"};
        for (int i = 0; i < Math.min(nombre, gabarits.length); i++) {
            sb.append(i + 1).append(". ").append(String.format(gabarits[i], secteur)).append("\n")
              .append("   Technologies : ").append(competences).append(" — Durée conseillée : 4 mois\n\n");
        }
        return new Reponse(sb.toString(), false);
    }

    // ------------------------------------------------------------------ 2. Matching etudiant <-> stage
    public List<Match> classerEtudiants(Stage stage) {
        Set<String> motsStage = tokens(stage.getSujet() + " " + nvl(stage.getDescription()) + " " +
                stage.getEntreprise().getSecteur());
        List<Match> res = new ArrayList<>();
        for (Etudiant e : etudiants.findSansStageEnCours()) {
            Set<String> motsEtu = tokens(nvl(e.getCompetences()) + " " + nvl(e.getFiliere()));
            Set<String> communs = new TreeSet<>(motsEtu);
            communs.retainAll(motsStage);
            int score = motsEtu.isEmpty() ? 0 : Math.min(100, communs.size() * 100 / Math.max(2, Math.min(motsEtu.size(), 5)));
            res.add(new Match(e, score, new ArrayList<>(communs)));
        }
        res.sort(Comparator.comparingInt(Match::score).reversed());
        return res;
    }

    public Reponse analyserMatching(Stage stage, List<Match> matches) {
        if (matches.isEmpty()) return new Reponse("Aucun étudiant disponible.", false);
        String liste = matches.stream().limit(5).map(m -> "- " + m.etudiant().getNomComplet() + " (" +
                nvl(m.etudiant().getFiliere()) + ", compétences : " + nvl(m.etudiant().getCompetences()) +
                ", score " + m.score() + "%)").collect(Collectors.joining("\n"));
        String prompt = "Stage : \"" + stage.getSujet() + "\" chez " + stage.getEntreprise().getNom() +
                " (secteur " + stage.getEntreprise().getSecteur() + "). " + nvl(stage.getDescription()) +
                "\nCandidats :\n" + liste +
                "\nRecommande le meilleur candidat en 3 phrases maximum et justifie ton choix.";
        String r = appeler(SYSTEM, prompt);
        if (r != null) return new Reponse(r, true);
        Match top = matches.get(0);
        return new Reponse("Meilleur profil : " + top.etudiant().getNomComplet() + " (" + top.score() +
                "%). Compétences en commun : " + (top.motsCommuns().isEmpty() ? "aucune" : String.join(", ", top.motsCommuns())) + ".", false);
    }

    // ------------------------------------------------------------------ 3. Redaction d'e-mails
    public Reponse genererEmail(Stage stage, String type) {
        String etu = stage.getEtudiant() != null ? stage.getEtudiant().getNomComplet() : "[Étudiant]";
        String ent = stage.getEntreprise().getNom();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String periode = stage.getDateDebut().format(f) + " au " + stage.getDateFin().format(f);
        String objectif = switch (type) {
            case "convocation" -> "convoquer l'étudiant à un entretien préalable avec l'entreprise";
            case "affectation" -> "notifier l'étudiant de l'affectation de son stage";
            case "relance" -> "relancer l'entreprise pour obtenir l'évaluation du stagiaire";
            default -> "remercier l'entreprise pour l'accueil du stagiaire";
        };
        String prompt = "Redige un e-mail professionnel en francais (objet + corps) pour " + objectif +
                ". Etudiant : " + etu + ". Entreprise : " + ent + ". Sujet : " + stage.getSujet() +
                ". Periode : " + periode + ". Signe : Le service des stages.";
        String r = appeler(SYSTEM, prompt);
        if (r != null) return new Reponse(r, true);

        String corps = switch (type) {
            case "convocation" -> "Bonjour " + etu + ",\n\nNous vous invitons à un entretien avec la société " + ent +
                    " concernant le stage « " + stage.getSujet() + " ».";
            case "affectation" -> "Bonjour " + etu + ",\n\nNous avons le plaisir de vous informer que le stage « " + stage.getSujet() +
                    " » au sein de " + ent + " vous a été attribué pour la période du " + periode + ".";
            case "relance" -> "Bonjour,\n\nNous vous remercions de bien vouloir nous transmettre la fiche d'évaluation de " + etu +
                    " pour le stage « " + stage.getSujet() + " » effectué du " + periode + ".";
            default -> "Bonjour,\n\nNous tenons à vous remercier pour l'accueil de " + etu + " au sein de " + ent +
                    " pendant son stage (« " + stage.getSujet() + " »).";
        };
        return new Reponse("Objet : Stage « " + stage.getSujet() + " »\n\n" + corps +
                "\n\nCordialement,\nLe service des stages", false);
    }

    // ------------------------------------------------------------------ 4. Chat avec contexte
    public Reponse discuter(String question) {
        String contexte = contexteStats();
        String r = appeler(SYSTEM + "\nVoici l'etat actuel de la base :\n" + contexte, question);
        if (r != null) return new Reponse(r, true);

        return new Reponse(repondreHorsLigne(question), false);
    }

    /** Assistant hors-ligne : reconnaissance d'intentions simples sur les donnees reelles. */
    private String repondreHorsLigne(String question) {
        String q = java.text.Normalizer.normalize(question.toLowerCase(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        java.time.LocalDate today = java.time.LocalDate.now();

        if (q.matches(".*\\b(bonjour|salut|hello|bonsoir|coucou|salam|hi)\\b.*"))
            return "Bonjour ! \uD83D\uDC4B Je suis l'assistant d'InternManager.\n\nEssayez par exemple :\n" +
                    "\u2022 Quels \u00e9tudiants n'ont pas de stage ?\n\u2022 Quels stages sont propos\u00e9s ?\n" +
                    "\u2022 Quels stages se terminent bient\u00f4t ?\n\u2022 Quelle est la note moyenne ?\n\u2022 Donne-moi un bilan global";
        if (q.contains("merci"))
            return "Avec plaisir ! \uD83D\uDE0A N'h\u00e9sitez pas si vous avez d'autres questions.";
        if (q.matches(".*\\b(aide|help|que peux|capable|comment)\\b.*"))
            return "Je peux r\u00e9pondre sur : les \u00e9tudiants (sans stage, liste), les entreprises et secteurs, " +
                    "les stages (propos\u00e9s, en cours, termin\u00e9s, fins proches), la note moyenne et le bilan global.\n" +
                    "Pour r\u00e9diger des e-mails ou des sujets de stage, utilisez les onglets \u00ab E-mails \u00bb et \u00ab Sujets de stage \u00bb.";

        if (q.contains("sans stage") || q.contains("disponible") || q.contains("libre") || q.contains("pas de stage")) {
            var l = etudiants.findSansStageEnCours();
            if (l.isEmpty()) return "Tous les \u00e9tudiants ont un stage en cours. \uD83C\uDF89";
            return l.size() + " \u00e9tudiant(s) sans stage en cours :\n" + l.stream()
                    .map(e -> "\u2022 " + e.getNomComplet() + " (" + (e.getFiliere() == null ? "-" : e.getFiliere()) + ")")
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("propos")) {
            var l = stages.findByEtat(EtatStage.PROPOSE);
            if (l.isEmpty()) return "Aucun stage propos\u00e9 pour le moment.";
            return l.size() + " stage(s) \u00e0 pourvoir :\n" + l.stream()
                    .map(x -> "\u2022 " + x.getSujet() + " \u2014 " + x.getEntreprise().getNom())
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("en cours") || q.contains("affect")) {
            var l = stages.findByEtat(EtatStage.AFFECTE);
            if (l.isEmpty()) return "Aucun stage en cours.";
            return l.size() + " stage(s) en cours :\n" + l.stream()
                    .map(x -> "\u2022 " + x.getEtudiant().getNomComplet() + " \u2192 " + x.getEntreprise().getNom() +
                            " (jusqu'au " + x.getDateFin() + ", " + x.getProgression() + "%)")
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("termin") && !q.contains("bientot")) {
            var l = stages.findByEtat(EtatStage.TERMINE);
            if (l.isEmpty()) return "Aucun stage termin\u00e9 pour le moment.";
            return l.size() + " stage(s) termin\u00e9(s) :\n" + l.stream()
                    .map(x -> "\u2022 " + x.getSujet() + (x.getNote() == null ? "" : " \u2014 note " + x.getNote() + "/20"))
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("moyenne") || q.contains("note")) {
            Double m = stages.moyenneNotes();
            return m == null ? "Aucune note n'a encore \u00e9t\u00e9 saisie."
                    : String.format("La note moyenne des stages \u00e9valu\u00e9s est de %.1f/20.", m);
        }
        if (q.contains("bientot") || q.contains("fin") || q.contains("echeance") || q.contains("prochain")) {
            var l = stages.findFinProche(today, today.plusDays(30));
            if (l.isEmpty()) return "Aucun stage ne se termine dans les 30 prochains jours. \uD83C\uDF89";
            return "Stages qui se terminent sous 30 jours :\n" + l.stream()
                    .map(x -> "\u2022 " + x.getEtudiant().getNomComplet() + " \u2014 " + x.getDateFin())
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("entreprise") || q.contains("secteur") || q.contains("partenaire")) {
            var l = entreprises.findAll();
            return l.size() + " entreprise(s) partenaire(s) :\n" + l.stream()
                    .map(e -> "\u2022 " + e.getNom() + " \u2014 " + e.getSecteur())
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("etudiant")) {
            var l = etudiants.findAll();
            return l.size() + " \u00e9tudiant(s) inscrit(s) :\n" + l.stream()
                    .map(e -> "\u2022 " + e.getNomComplet() + " (" + e.getNumInscription() + ")")
                    .collect(Collectors.joining("\n"));
        }
        if (q.contains("stage") || q.contains("bilan") || q.contains("global") || q.contains("etat") || q.contains("statistique"))
            return "Bilan global :\n" + contexteStats();

        return "Je n'ai pas bien compris. \uD83E\uDD14 Essayez : \u00ab Quels \u00e9tudiants n'ont pas de stage ? \u00bb, " +
                "\u00ab Quels stages sont propos\u00e9s ? \u00bb ou \u00ab Donne-moi un bilan global \u00bb.\n" +
                "(Pour des r\u00e9ponses libres, activez l'IA g\u00e9n\u00e9rative avec AI_API_KEY.)";
    }

    private String contexteStats() {
        return "Étudiants : " + etudiants.count() + "\nEntreprises : " + entreprises.count() +
                "\nStages proposés : " + stages.countByEtat(EtatStage.PROPOSE) +
                "\nStages affectés : " + stages.countByEtat(EtatStage.AFFECTE) +
                "\nStages terminés : " + stages.countByEtat(EtatStage.TERMINE);
    }

    // ------------------------------------------------------------------ utilitaires
    private static String nvl(String s) { return s == null ? "" : s; }

    private static final Set<String> STOP = Set.of("de", "du", "des", "la", "le", "les", "et", "en", "un", "une", "pour",
            "dans", "avec", "sur", "au", "aux", "d", "l", "a");

    private static Set<String> tokens(String text) {
        return Arrays.stream(text.toLowerCase().split("[^\\p{L}\\p{N}+#]+"))
                .filter(t -> t.length() > 1 && !STOP.contains(t))
                .collect(Collectors.toCollection(TreeSet::new));
    }
}
