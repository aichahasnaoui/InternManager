<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="d-flex flex-wrap justify-content-between align-items-start mb-4 gap-2">
  <div><span class="badge-etat etat-${stage.etat}">${stage.etat.label}</span>
    <h1 class="page-title mt-2" style="font-size:1.5rem"><c:out value="${stage.sujet}"/></h1>
    <p class="page-sub"><a class="text-decoration-none" href="${ctx}/entreprises/${stage.entreprise.id}"><i class="bi bi-building"></i> <c:out value="${stage.entreprise.nom}"/></a></p></div>
  <div class="d-flex gap-2">
    <a href="${ctx}/stages/${stage.id}/modifier" class="btn btn-soft"><i class="bi bi-pencil me-1"></i>Modifier</a>
    <form method="post" action="${ctx}/stages/${stage.id}/supprimer" onsubmit="return confirm('Supprimer ce stage ?')"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
      <button class="btn btn-outline-danger" style="border-radius:10px"><i class="bi bi-trash"></i></button></form>
  </div>
</div>

<div class="row g-3">
  <div class="col-lg-7">
    <div class="card-im mb-3"><div class="card-header-im">Informations</div><div class="card-body-im">
      <p><c:out value="${stage.description}" default="Aucune description."/></p>
      <div class="row small">
        <div class="col-6 mb-2"><span class="text-muted d-block">Début</span><strong>${stage.dateDebut}</strong></div>
        <div class="col-6 mb-2"><span class="text-muted d-block">Fin</span><strong>${stage.dateFin}</strong></div>
        <div class="col-6"><span class="text-muted d-block">Durée</span><strong>${stage.dureeJours} jours</strong></div>
        <div class="col-6"><span class="text-muted d-block">Étudiant</span>
          <strong><c:choose><c:when test="${stage.etudiant != null}"><a href="${ctx}/etudiants/${stage.etudiant.id}" class="text-decoration-none"><c:out value="${stage.etudiant.nomComplet}"/></a></c:when><c:otherwise>Non affecté</c:otherwise></c:choose></strong></div>
      </div>
      <div class="mt-3"><div class="d-flex justify-content-between small"><span>Avancement</span><strong>${stage.progression}%</strong></div>
        <div class="progress mt-1"><div class="progress-bar" style="width:${stage.progression}%"></div></div></div>
      <c:if test="${stage.etat == 'TERMINE'}">
        <hr><div class="small"><strong>Note : </strong><c:out value="${stage.note != null ? stage.note.toString().concat('/20') : 'non évaluée'}"/>
        <div class="text-muted mt-1"><c:out value="${stage.commentaireTuteur}"/></div></div>
      </c:if>
    </div></div>

    <c:if test="${stage.etat == 'AFFECTE'}">
      <div class="card-im"><div class="card-header-im">Clôturer le stage</div><div class="card-body-im">
        <form method="post" action="${ctx}/stages/${stage.id}/terminer" class="row g-2"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <div class="col-md-3"><input type="number" min="0" max="20" name="note" class="form-control" placeholder="Note /20"></div>
          <div class="col-md-6"><input name="commentaire" class="form-control" placeholder="Commentaire du tuteur"></div>
          <div class="col-md-3"><button class="btn btn-im w-100"><i class="bi bi-flag-fill me-1"></i>Terminer</button></div>
        </form>
        <form method="post" action="${ctx}/stages/${stage.id}/liberer" class="mt-3"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <button class="btn btn-soft btn-sm"><i class="bi bi-arrow-counterclockwise me-1"></i>Annuler l'affectation</button></form>
      </div></div>
    </c:if>
  </div>

  <div class="col-lg-5">
    <c:if test="${stage.etat == 'PROPOSE'}">
      <div class="card-im mb-3"><div class="card-header-im">Attribuer à un étudiant</div><div class="card-body-im">
        <form method="post" action="${ctx}/stages/${stage.id}/affecter" class="d-flex gap-2"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <select name="etudiantId" class="form-select" required>
            <option value="">— Choisir —</option>
            <c:forEach var="e" items="${etudiants}"><option value="${e.id}"><c:out value="${e.nomComplet}"/> (${e.numInscription})</option></c:forEach>
          </select><button class="btn btn-im">Attribuer</button></form>
      </div></div>

      <div class="card-im mb-3"><div class="card-header-im"><span><i class="bi bi-stars text-primary me-1"></i>Matching IA</span>
        <button class="btn btn-soft btn-sm" onclick="analyse()">Analyse ${iaActive ? iaNom : 'locale'}</button></div>
        <div class="card-body-im">
        <c:forEach var="m" items="${matches}" end="3">
          <div class="d-flex align-items-center gap-3 mb-3">
            <div class="avatar">${m.etudiant.initiales}</div>
            <div class="flex-grow-1"><div class="d-flex justify-content-between"><strong><c:out value="${m.etudiant.nomComplet}"/></strong><span class="score">${m.score}%</span></div>
              <div class="score-bar"><span style="width:${m.score}%"></span></div>
              <c:forEach var="w" items="${m.motsCommuns}"><span class="chip">${w}</span></c:forEach></div>
            <form method="post" action="${ctx}/stages/${stage.id}/affecter"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/><input type="hidden" name="etudiantId" value="${m.etudiant.id}">
              <button class="btn-icon" title="Attribuer"><i class="bi bi-check2"></i></button></form>
          </div>
        </c:forEach>
        <c:if test="${empty matches}"><div class="text-muted small">Aucun étudiant disponible.</div></c:if>
        <div class="ai-out small d-none" id="analyse"></div>
      </div></div>
    </c:if>

    <div class="card-im"><div class="card-header-im"><span><i class="bi bi-envelope-paper text-primary me-1"></i>E-mail rédigé par l'IA</span></div>
      <div class="card-body-im">
        <div class="d-flex gap-2 mb-2">
          <select id="mailType" class="form-select form-select-sm">
            <option value="affectation">Notification d'affectation</option><option value="convocation">Convocation entretien</option>
            <option value="relance">Relance évaluation</option><option value="remerciement">Remerciement entreprise</option></select>
          <button class="btn btn-im btn-sm" onclick="mail()">Générer</button></div>
        <div class="ai-out small d-none" id="mail"></div>
      </div></div>
  </div>
</div>
<script>
const post=(u,p)=>fetch('${ctx}'+u,{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:new URLSearchParams(p||{})}).then(r=>r.json());
async function analyse(){const o=document.getElementById('analyse');o.classList.remove('d-none');o.innerHTML='<span class="spin"></span> Analyse en cours...';o.textContent=(await post('/ai/api/matching/${stage.id}')).texte;}
async function mail(){const o=document.getElementById('mail');o.classList.remove('d-none');o.innerHTML='<span class="spin"></span> Rédaction...';
  o.textContent=(await post('/ai/api/email',{stageId:${stage.id},type:document.getElementById('mailType').value})).texte;}
</script>
<%@ include file="../layout/footer.jspf" %>
