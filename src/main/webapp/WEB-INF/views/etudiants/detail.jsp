<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="card-im mb-4"><div class="card-body-im d-flex flex-wrap align-items-center gap-4">
  <div class="avatar lg">${etudiant.initiales}</div>
  <div class="flex-grow-1">
    <h2 class="fw-bold mb-0"><c:out value="${etudiant.nomComplet}"/></h2>
    <div class="text-muted"><i class="bi bi-envelope"></i> <c:out value="${etudiant.email}"/> &nbsp;·&nbsp; N° <code>${etudiant.numInscription}</code> &nbsp;·&nbsp; <c:out value="${etudiant.filiere}"/></div>
    <div class="mt-2"><c:forTokens var="t" items="${etudiant.competences}" delims=","><span class="chip"><c:out value="${fn:trim(t)}"/></span></c:forTokens></div>
  </div>
  <a href="${ctx}/etudiants/${etudiant.id}/modifier" class="btn btn-soft"><i class="bi bi-pencil me-1"></i>Modifier</a>
</div></div>
<div class="card-im"><div class="card-header-im">Stages de l'étudiant</div>
<div class="table-responsive"><table class="table table-im"><thead><tr><th>Sujet</th><th>Entreprise</th><th>Période</th><th>État</th><th>Note</th></tr></thead><tbody>
<c:forEach var="s" items="${stages}"><tr>
  <td><a href="${ctx}/stages/${s.id}" class="text-decoration-none fw-semibold">${s.sujet}</a></td><td>${s.entreprise.nom}</td>
  <td class="small">${s.dateDebut} → ${s.dateFin}</td><td><span class="badge-etat etat-${s.etat}">${s.etat.label}</span></td>
  <td><c:out value="${s.note != null ? s.note.toString().concat('/20') : '—'}"/></td></tr></c:forEach></tbody></table>
<c:if test="${empty stages}"><div class="empty"><i class="bi bi-briefcase"></i><p>Aucun stage pour cet étudiant</p></div></c:if></div></div>
<%@ include file="../layout/footer.jspf" %>
