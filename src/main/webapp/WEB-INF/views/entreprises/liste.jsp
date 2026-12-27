<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
  <div><h1 class="page-title">Entreprises partenaires</h1><p class="page-sub">${fn:length(entreprises)} entreprise(s)</p></div>
  <a href="${ctx}/entreprises/nouveau" class="btn btn-im"><i class="bi bi-building-add me-1"></i>Nouvelle entreprise</a>
</div>
<form class="search-box mb-4" style="max-width:420px" method="get"><i class="bi bi-search"></i>
  <input class="form-control" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher nom, secteur, adresse..."></form>
<div class="row g-3">
<c:forEach var="e" items="${entreprises}">
  <div class="col-md-6 col-xl-4"><div class="card-im h-100 fade-in"><div class="card-body-im">
    <div class="d-flex align-items-center gap-3 mb-3"><div class="avatar alt">${e.initiale}</div>
      <div><a href="${ctx}/entreprises/${e.id}" class="fw-bold text-decoration-none text-body fs-5"><c:out value="${e.nom}"/></a>
      <div><span class="chip"><c:out value="${e.secteur}"/></span></div></div></div>
    <div class="small text-muted mb-1"><i class="bi bi-geo-alt me-1"></i><c:out value="${e.adresse}"/></div>
    <div class="small text-muted mb-3"><i class="bi bi-envelope me-1"></i><c:out value="${e.contactEmail}"/></div>
    <div class="d-flex justify-content-between align-items-center">
      <span class="small"><strong>${fn:length(e.stages)}</strong> stage(s)</span>
      <div class="d-inline-flex align-items-center gap-2"><a class="btn-icon propose" href="${ctx}/stages/nouveau?entrepriseId=${e.id}" title="Proposer un stage"><i class="bi bi-plus-lg"></i></a>
        <a class="btn-icon edit" href="${ctx}/entreprises/${e.id}/modifier" title="Modifier"><i class="bi bi-pencil"></i></a>
        <form class="d-inline" method="post" action="${ctx}/entreprises/${e.id}/supprimer" onsubmit="return confirm('Supprimer cette entreprise ?')"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <button class="btn-icon danger"><i class="bi bi-trash"></i></button></form></div></div>
  </div></div></div>
</c:forEach></div>
<c:if test="${empty entreprises}"><div class="empty"><i class="bi bi-building"></i><p>Aucune entreprise trouvée</p></div></c:if>
<%@ include file="../layout/footer.jspf" %>
