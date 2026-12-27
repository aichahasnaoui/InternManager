# InternManager — Gestion des stages (Spring MVC)

Application web de gestion des stages : étudiants, entreprises partenaires, stages, avec un assistant IA.

## Stack
Spring Boot 3 (Spring MVC) · Spring Data JPA · JSP/JSTL · Bootstrap 5 · Chart.js · H2 (ou MySQL) · API Claude (optionnelle)

## Architecture
| Couche | Package / dossier | Contenu |
|---|---|---|
| Model | `com.internmanager.model` | `Etudiant`, `Entreprise`, `Stage`, `EtatStage` |
| DAO | `com.internmanager.dao` | interfaces Spring Data JPA |
| Service | `com.internmanager.service` | règles métier (`StageService`) + `AiService` |
| Controller | `com.internmanager.controller` | Home, Etudiant, Entreprise, Stage, Ai |
| Vues | `src/main/webapp/WEB-INF/views` | pages JSP + Bootstrap |

## Lancer
```bash
mvn spring-boot:run
# http://localhost:8080
```
Des données de démonstration sont créées au premier démarrage. Console H2 : `/h2-console`
(JDBC URL `jdbc:h2:file:./data/internmanager`, user `sa`).

## Activer l'IA générative (optionnel)
Variables d'environnement : `AI_PROVIDER`, `AI_API_KEY`, `AI_MODEL` (optionnel).

| Fournisseur | `AI_PROVIDER` | Clé | Où l'obtenir |
|---|---|---|---|
| Google Gemini (offre gratuite) | `gemini` | oui | https://aistudio.google.com/apikey |
| Groq (offre gratuite) | `groq` | oui | https://console.groq.com/keys |
| Ollama (local, 100 % gratuit) | `ollama` | non | https://ollama.com (puis `ollama pull llama3.2`) |
| OpenRouter (modèles `:free`) | `openrouter` | oui | https://openrouter.ai/keys |
| Claude | `anthropic` | oui (payant) | https://console.anthropic.com |

Sans clé, l'assistant fonctionne en mode hors-ligne (heuristiques locales).

## Sécurité
Spring Security + OpenID Connect (Google) + code de vérification (2FA) par e-mail.

**Flux** : connexion (Google *ou* e-mail/mot de passe) → code à 6 chiffres → accès à l'application.

| Mesure | Détail |
|---|---|
| Jeton Google | Authorization Code Flow OIDC ; Spring valide signature, émetteur, audience, `state` et `nonce` du jeton ID |
| Comptes autorisés | Un e-mail Google *vérifié* ET présent dans la table des utilisateurs (page Administration) |
| Code 2FA | 6 chiffres (`SecureRandom`), haché SHA-256 + sel, valable 5 min, 3 essais, renvoi toutes les 30 s |
| Mots de passe | BCrypt (coût 12) ; anti force brute : 5 échecs = verrouillage 10 min |
| Session | Cookie HttpOnly + SameSite=Lax, expiration 30 min, nouvel identifiant de session après connexion |
| CSRF | Jeton obligatoire sur tous les formulaires et appels `fetch` POST |
| Rôles | `ADMIN` (gère les utilisateurs) et `RESPONSABLE` |

**Premier lancement** : un administrateur est créé (`APP_ADMIN_EMAIL`, mot de passe aléatoire affiché dans la console, ou `APP_ADMIN_PASSWORD`).

**Variables d'environnement**
```
APP_ADMIN_EMAIL=votre.adresse@gmail.com
GOOGLE_CLIENT_ID=...        GOOGLE_CLIENT_SECRET=...
```
**Google Cloud** (https://console.cloud.google.com) : *API et services → Identifiants → Créer des identifiants → ID client OAuth* (type « Application Web »), URI de redirection autorisé : `http://localhost:8080/login/oauth2/code/google`. Configurer aussi l'écran de consentement (utilisateurs de test = vos adresses Gmail).

**E-mail du code** : décommentez `spring.mail.*` dans `application.properties` (Gmail : activer la validation en 2 étapes puis créer un « mot de passe d'application »). Sans SMTP, le code s'affiche dans la console (mode développement).

En production : HTTPS obligatoire (`server.servlet.session.cookie.secure=true`).

## Fonctionnalités
**Demandées** : CRUD étudiants / entreprises / stages, attribution d'un stage, suivi des états (proposé → affecté → terminé).

**Ajoutées**
- Tableau de bord (statistiques, graphiques, alertes de fin de stage)
- Recherche et filtres, barre de progression calculée selon les dates
- Règle métier : un seul stage en cours par étudiant ; validation des dates
- Clôture automatique des stages échus, évaluation tuteur (note /20 + commentaire)
- Export CSV des stages, protection contre la suppression d'éléments liés
- **IA** : suggestions de sujets, matching étudiant/stage, rédaction d'e-mails, chat contextuel

**Idées d'évolution** : authentification (Spring Security, rôles responsable/étudiant), upload de conventions PDF, notifications e-mail, calendrier des soutenances, tuteurs académiques.

## Configuration locale des secrets (Google + e-mail)
Copiez `src/main/resources/application-local.properties.example` en `application-local.properties`, renseignez l'ID client Google et le mot de passe d'application Gmail, puis lancez avec `SPRING_PROFILES_ACTIVE=local`. Ce fichier est ignoré par Git.

## Déploiement sur Azure (conteneur Docker)

**Architecture** : Azure App Service (Linux, conteneur) + Azure Database for MySQL Flexible Server. HTTPS fourni par Azure (`https://<nom>.azurewebsites.net`).

1. **Base de données** : créer *Azure Database for MySQL – Flexible Server* (SKU Burstable B1ms), une base `internmanager`, SSL activé. Autoriser l'accès des services Azure (règle de pare-feu « Allow Azure services »).
2. **Image** : construire l'image avec le `Dockerfile` du projet et la publier dans *Azure Container Registry* (ou Docker Hub / GHCR) :
   `az acr build -r <registre> -t internmanager:1 .`
3. **Application** : créer un *Web App for Containers* (Linux, plan B1) pointant sur cette image.
4. **Paramètres d'application** (*Configuration → Variables d'environnement*), jamais dans le code :

| Variable | Valeur |
|---|---|
| `WEBSITES_PORT` | `8080` |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_HOST` | `<serveur>.mysql.database.azure.com` |
| `DB_NAME` / `DB_USER` / `DB_PASSWORD` | base, utilisateur et mot de passe MySQL |
| `APP_ADMIN_EMAIL` | votre vraie adresse (premier administrateur) |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | identifiants OAuth Google |
| `SPRING_MAIL_HOST` / `SPRING_MAIL_PORT` | ex. `smtp.gmail.com` / `587` |
| `SPRING_MAIL_USERNAME` / `SPRING_MAIL_PASSWORD` | compte SMTP (mot de passe d'application) |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH` | `true` |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE` | `true` |
| `AI_PROVIDER` / `AI_API_KEY` | (facultatif) fournisseur d'IA et sa clé |

5. **Google** : ajouter l'URI de redirection `https://<nom>.azurewebsites.net/login/oauth2/code/google`.
6. **Premier démarrage** : le mot de passe de l'administrateur généré s'affiche dans les journaux (*Flux de journaux*). Notez-le puis connectez-vous.

Test local du profil production : `docker compose up --build`.
