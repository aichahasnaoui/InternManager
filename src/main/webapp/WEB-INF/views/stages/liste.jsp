<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
  <div><h1 class="page-title">Stages</h1><p class="page-sub">${fn:length(stages)} stage(s) — suivi de l'état d'avancement</p></div>
  <div class="d-flex gap-2">
    <a href="${ctx}/stages/export.csv" class="btn btn-soft"><i class="bi bi-download me-1"></i>Export CSV</a>
    <a href="${ctx}/stages/nouveau" class="btn btn-im"><i class="bi bi-plus-lg me-1"></i>Nouveau stage</a>
  </div>
</div>
<div class="card-im">
  <div class="card-header-im flex-wrap gap-2">
    <form class="d-flex flex-wrap gap-2 w-100" method="get">
      <div class="search-box flex-grow-1" style="max-width:380px"><i class="bi bi-search"></i>
        <input class="form-control" name="q" value="<c:out value='${q}'/>" placeholder="Sujet, entreprise, étudiant..."></div>
      <select class="form-select" name="etat" style="max-width:190px" onchange="this.form.submit()">
        <option value="">Tous les états</option>
        <c:forEach var="e" items="${etats}"><option value="${e}" ${e == etat ? 'selected' : ''}>${e.label}</option></c:forEach>
      </select>
      <button class="btn btn-soft">Filtrer</button>
    </form>
  </div>
  <div class="table-responsive"><table class="table table-im">
    <thead><tr><th>Sujet</th><th>Entreprise</th><th>Étudiant</th><th>Période</th><th style="width:150px">Avancement</th><th>État</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="s" items="${stages}">
      <tr>
        <td style="max-width:300px"><a class="fw-semibold text-decoration-none text-body" href="${ctx}/stages/${s.id}"><c:out value="${s.sujet}"/></a></td>
        <td><c:out value="${s.entreprise.nom}"/></td>
        <td><c:out value="${s.etudiant != null ? s.etudiant.nomComplet : '—'}"/></td>
        <td class="small text-muted">${s.dateDebut}<br>${s.dateFin}</td>
        <td><div class="progress"><div class="progress-bar" style="width:${s.progression}%"></div></div><small class="text-muted">${s.progression}%</small></td>
        <td><span class="badge-etat etat-${s.etat}">${s.etat.label}</span></td>
        <td class="text-end"><a class="btn-icon" href="${ctx}/stages/${s.id}"><i class="bi bi-eye"></i></a>
          <a class="btn-icon" href="${ctx}/stages/${s.id}/modifier"><i class="bi bi-pencil"></i></a></td>
      </tr>
    </c:forEach></tbody></table>
    <c:if test="${empty stages}"><div class="empty"><i class="bi bi-briefcase"></i><p class="mt-2">Aucun stage trouvé</p></div></c:if>
  </div>
</div>
<div class="mt-3"><form method="post" action="${ctx}/stages/cloturer-echus" onsubmit="return confirm('Clôturer tous les stages dont la date de fin est dépassée ?')"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <button class="btn btn-soft btn-sm"><i class="bi bi-check2-all me-1"></i>Clôturer les stages échus</button></form></div>
<%@ include file="../layout/footer.jspf" %>
