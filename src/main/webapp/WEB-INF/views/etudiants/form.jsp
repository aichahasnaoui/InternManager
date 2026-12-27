<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<h1 class="page-title mb-1">${etudiant.id == null ? 'Nouvel étudiant' : 'Modifier l\'étudiant'}</h1>
<p class="page-sub mb-4">Renseignez les informations de l'étudiant</p>
<div class="card-im" style="max-width:820px"><div class="card-body-im">
<form:form method="post" action="${ctx}/etudiants/save" modelAttribute="etudiant">
  <form:hidden path="id"/>
  <div class="row g-3">
    <div class="col-md-6"><label class="form-label">Numéro d'inscription</label>
      <form:input path="numInscription" cssClass="form-control"/><form:errors path="numInscription" cssClass="text-danger small"/></div>
    <div class="col-md-6"><label class="form-label">Filière</label><form:input path="filiere" cssClass="form-control" placeholder="Génie Logiciel"/></div>
    <div class="col-md-6"><label class="form-label">Nom</label><form:input path="nom" cssClass="form-control"/><form:errors path="nom" cssClass="text-danger small"/></div>
    <div class="col-md-6"><label class="form-label">Prénom</label><form:input path="prenom" cssClass="form-control"/><form:errors path="prenom" cssClass="text-danger small"/></div>
    <div class="col-12"><label class="form-label">E-mail</label><form:input path="email" cssClass="form-control"/><form:errors path="email" cssClass="text-danger small"/></div>
    <div class="col-12"><label class="form-label">Compétences <span class="text-muted fw-normal">(séparées par des virgules — utilisées par l'IA)</span></label>
      <form:input path="competences" cssClass="form-control" placeholder="Java, Spring, SQL"/></div>
  </div>
  <div class="mt-4 d-flex gap-2"><button class="btn btn-im"><i class="bi bi-check2 me-1"></i>Enregistrer</button>
    <a href="${ctx}/etudiants" class="btn btn-cancel">Annuler</a></div>
</form:form></div></div>
<%@ include file="../layout/footer.jspf" %>
