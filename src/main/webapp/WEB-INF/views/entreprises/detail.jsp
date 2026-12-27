<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="card-im mb-4"><div class="card-body-im d-flex flex-wrap align-items-center gap-4">
  <div class="avatar alt lg">${entreprise.initiale}</div>
  <div class="flex-grow-1"><h2 class="fw-bold mb-0"><c:out value="${entreprise.nom}"/></h2>
    <div class="text-muted"><span class="chip"><c:out value="${entreprise.secteur}"/></span>
    <i class="bi bi-geo-alt"></i> <c:out value="${entreprise.adresse}"/> · <i class="bi bi-envelope"></i> <c:out value="${entreprise.contactEmail}"/></div></div>
  <a href="${ctx}/stages/nouveau?entrepriseId=${entreprise.id}" class="btn btn-propose"><i class="bi bi-plus-lg me-1"></i>Proposer un stage</a>
</div></div>
<div class="card-im"><div class="card-header-im">Stages de l'entreprise</div>
<div class="table-responsive"><table class="table table-im"><thead><tr><th>Sujet</th><th>Étudiant</th><th>Période</th><th>État</th></tr></thead><tbody>
<c:forEach var="s" items="${stages}"><tr>
  <td><a href="${ctx}/stages/${s.id}" class="text-decoration-none fw-semibold">${s.sujet}</a></td>
  <td><c:out value="${s.etudiant != null ? s.etudiant.nomComplet : '—'}"/></td>
  <td class="small">${s.dateDebut} → ${s.dateFin}</td><td><span class="badge-etat etat-${s.etat}">${s.etat.label}</span></td></tr></c:forEach></tbody></table>
<c:if test="${empty stages}"><div class="empty"><i class="bi bi-briefcase"></i><p>Aucun stage proposé</p></div></c:if></div></div>
<%@ include file="../layout/footer.jspf" %>
