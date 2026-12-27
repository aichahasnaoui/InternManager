<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<h1 class="page-title mb-1">${entreprise.id == null ? 'Nouvelle entreprise' : 'Modifier l\'entreprise'}</h1>
<p class="page-sub mb-4">Informations de l'entreprise partenaire</p>
<div class="card-im" style="max-width:820px"><div class="card-body-im">
<form:form method="post" action="${ctx}/entreprises/save" modelAttribute="entreprise">
  <form:hidden path="id"/>
  <div class="row g-3">
    <div class="col-md-6"><label class="form-label">Nom</label><form:input path="nom" cssClass="form-control"/><form:errors path="nom" cssClass="text-danger small"/></div>
    <div class="col-md-6"><label class="form-label">Secteur d'activité</label><form:input path="secteur" cssClass="form-control" placeholder="Développement logiciel"/><form:errors path="secteur" cssClass="text-danger small"/></div>
    <div class="col-12"><label class="form-label">Adresse</label><form:input path="adresse" cssClass="form-control"/><form:errors path="adresse" cssClass="text-danger small"/></div>
    <div class="col-12"><label class="form-label">E-mail de contact</label><form:input path="contactEmail" cssClass="form-control"/><form:errors path="contactEmail" cssClass="text-danger small"/></div>
  </div>
  <div class="mt-4 d-flex gap-2"><button class="btn btn-im"><i class="bi bi-check2 me-1"></i>Enregistrer</button>
    <a href="${ctx}/entreprises" class="btn btn-cancel">Annuler</a></div>
</form:form></div></div>
<%@ include file="../layout/footer.jspf" %>
