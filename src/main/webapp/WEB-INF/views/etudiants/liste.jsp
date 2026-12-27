<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
  <div><h1 class="page-title">Étudiants</h1><p class="page-sub">${fn:length(etudiants)} étudiant(s)</p></div>
  <a href="${ctx}/etudiants/nouveau" class="btn btn-im"><i class="bi bi-person-plus me-1"></i>Ajouter un étudiant</a>
</div>
<div class="card-im">
  <div class="card-header-im">
    <form class="search-box w-100" style="max-width:380px" method="get"><i class="bi bi-search"></i>
      <input class="form-control" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher nom, prénom, n° inscription..."></form>
  </div>
  <div class="table-responsive"><table class="table table-im">
    <thead><tr><th>Étudiant</th><th>N° inscription</th><th>Filière</th><th>Compétences</th><th class="text-end">Actions</th></tr></thead>
    <tbody>
    <c:forEach var="e" items="${etudiants}">
      <tr>
        <td><div class="d-flex align-items-center gap-3"><div class="avatar">${e.initiales}</div>
          <div><a class="fw-semibold text-decoration-none text-body" href="${ctx}/etudiants/${e.id}"><c:out value="${e.nomComplet}"/></a>
          <div class="small text-muted"><c:out value="${e.email}"/></div></div></div></td>
        <td><code><c:out value="${e.numInscription}"/></code></td>
        <td><c:out value="${e.filiere}"/></td>
        <td><c:forTokens var="t" items="${e.competences}" delims=","><span class="chip"><c:out value="${fn:trim(t)}"/></span></c:forTokens></td>
        <td class="text-end"><div class="d-inline-flex align-items-center gap-2">
          <a class="btn-icon edit" href="${ctx}/etudiants/${e.id}/modifier" title="Modifier"><i class="bi bi-pencil"></i></a>
          <form class="d-inline" method="post" action="${ctx}/etudiants/${e.id}/supprimer" onsubmit="return confirm('Supprimer cet étudiant ?')"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn-icon danger" title="Supprimer"><i class="bi bi-trash"></i></button></form>
        </div></td></tr>
    </c:forEach></tbody></table>
    <c:if test="${empty etudiants}"><div class="empty"><i class="bi bi-people"></i><p class="mt-2">Aucun étudiant trouvé</p></div></c:if>
  </div>
</div>
<%@ include file="../layout/footer.jspf" %>
