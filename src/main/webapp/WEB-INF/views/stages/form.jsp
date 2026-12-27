<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<h1 class="page-title mb-1">${stage.id == null ? 'Nouveau stage' : 'Modifier le stage'}</h1>
<p class="page-sub mb-4">Enregistrez un stage proposé par une entreprise partenaire</p>
<div class="row g-3"><div class="col-lg-8">
<div class="card-im"><div class="card-body-im">
<form:form method="post" action="${ctx}/stages/save" modelAttribute="stage">
  <form:hidden path="id"/>
  <div class="row g-3">
    <div class="col-12"><label class="form-label">Sujet</label><form:input path="sujet" cssClass="form-control" id="sujet"/><form:errors path="sujet" cssClass="text-danger small"/></div>
    <div class="col-12"><label class="form-label">Description</label><form:textarea path="description" rows="4" cssClass="form-control" id="description"/></div>
    <div class="col-12"><label class="form-label">Entreprise</label>
      <form:select path="entreprise.id" cssClass="form-select" id="entreprise">
        <form:option value="" label="— Choisir une entreprise —"/>
        <form:options items="${entreprises}" itemValue="id" itemLabel="nom"/>
      </form:select><form:errors path="entreprise" cssClass="text-danger small"/></div>
    <div class="col-md-6"><label class="form-label">Date de début</label><form:input type="date" path="dateDebut" cssClass="form-control"/><form:errors path="dateDebut" cssClass="text-danger small"/></div>
    <div class="col-md-6"><label class="form-label">Date de fin</label><form:input type="date" path="dateFin" cssClass="form-control"/><form:errors path="dateFin" cssClass="text-danger small"/></div>
    <div class="col-12"><form:errors path="periodeValide" cssClass="text-danger small"/></div>
  </div>
  <div class="mt-4 d-flex gap-2"><button class="btn btn-im"><i class="bi bi-check2 me-1"></i>Enregistrer</button>
    <a href="${ctx}/stages" class="btn btn-cancel">Annuler</a></div>
</form:form></div></div></div>
<div class="col-lg-4"><div class="card-im"><div class="card-body-im">
  <h6 class="fw-bold"><i class="bi bi-stars text-primary me-1"></i>Aide de l'IA</h6>
  <p class="small text-muted">Générez des idées de sujets selon le secteur de l'entreprise choisie.</p>
  <button type="button" class="btn btn-soft w-100" onclick="idees()"><i class="bi bi-lightbulb me-1"></i>Suggérer des sujets</button>
  <div class="ai-out small mt-3 d-none" id="out"></div>
</div></div></div></div>
<script>
async function idees(){
  const sel=document.getElementById('entreprise'); const out=document.getElementById('out');
  const secteur=sel.value?sel.options[sel.selectedIndex].text:'informatique';
  out.classList.remove('d-none'); out.innerHTML='<span class="spin"></span> Génération...';
  const r=await fetch('${ctx}/ai/api/sujets',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},
    body:new URLSearchParams({secteur:secteur,competences:'Java, Spring, SQL, Web',nombre:3})});
  const j=await r.json(); out.textContent=j.texte;
}
</script>
<%@ include file="../layout/footer.jspf" %>
