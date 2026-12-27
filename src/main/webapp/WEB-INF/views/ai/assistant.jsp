<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="ai-hero mb-4">
  <h1 class="page-title text-white"><i class="bi bi-stars me-2"></i>Assistant IA</h1>
  <p class="mb-2 opacity-75">Idées de sujets, rédaction d'e-mails, matching étudiant/stage et questions sur vos données.</p>
</div>

<ul class="nav nav-pills mb-3 gap-2">
  <li class="nav-item"><button class="nav-link active" data-bs-toggle="pill" data-bs-target="#t1"><i class="bi bi-lightbulb me-1"></i>Sujets de stage</button></li>
  <li class="nav-item"><button class="nav-link" data-bs-toggle="pill" data-bs-target="#t2"><i class="bi bi-envelope-paper me-1"></i>E-mails</button></li>
  <li class="nav-item"><button class="nav-link" data-bs-toggle="pill" data-bs-target="#t3"><i class="bi bi-chat-dots me-1"></i>Chat</button></li>
</ul>

<div class="tab-content">
  <div class="tab-pane fade show active" id="t1"><div class="card-im"><div class="card-body-im">
    <div class="row g-3 align-items-end">
      <div class="col-md-4"><label class="form-label">Secteur d'activité</label>
        <input id="secteur" class="form-control" list="secteurs" value="Développement logiciel">
        <datalist id="secteurs"><c:forEach var="e" items="${entreprises}"><option value="${e.secteur}"></c:forEach></datalist></div>
      <div class="col-md-4"><label class="form-label">Compétences de l'étudiant</label><input id="comp" class="form-control" value="Java, Spring, SQL"></div>
      <div class="col-md-2"><label class="form-label">Nombre</label><input id="nb" type="number" min="1" max="6" value="3" class="form-control"></div>
      <div class="col-md-2"><button class="btn btn-im w-100" onclick="sujets()">Générer</button></div>
    </div>
    <div class="ai-out mt-3" id="outSujets">Les suggestions apparaîtront ici.</div>
  </div></div></div>

  <div class="tab-pane fade" id="t2"><div class="card-im"><div class="card-body-im">
    <div class="row g-3 align-items-end">
      <div class="col-md-5"><label class="form-label">Stage</label>
        <select id="stageId" class="form-select"><c:forEach var="s" items="${stages}"><option value="${s.id}"><c:out value="${s.sujet}"/> — ${s.entreprise.nom}</option></c:forEach></select></div>
      <div class="col-md-4"><label class="form-label">Type de message</label>
        <select id="type" class="form-select"><option value="affectation">Notification d'affectation</option><option value="convocation">Convocation entretien</option>
        <option value="relance">Relance évaluation</option><option value="remerciement">Remerciement entreprise</option></select></div>
      <div class="col-md-3"><button class="btn btn-im w-100" onclick="mail()">Rédiger</button></div>
    </div>
    <div class="ai-out mt-3" id="outMail">Le brouillon d'e-mail apparaîtra ici.</div>
    <button class="btn btn-soft btn-sm mt-2" onclick="navigator.clipboard.writeText(document.getElementById('outMail').textContent)"><i class="bi bi-clipboard me-1"></i>Copier</button>
  </div></div></div>

  <div class="tab-pane fade" id="t3"><div class="card-im"><div class="card-body-im">
    <div class="chat-box mb-3" id="chat"><div class="msg bot">Bonjour ! Posez-moi une question sur vos étudiants, entreprises ou stages.</div></div>
    <form class="d-flex gap-2" onsubmit="send(event)"><input id="msg" class="form-control" placeholder="Ex : Quel est l'état global des stages ?" autocomplete="off">
      <button class="btn btn-im"><i class="bi bi-send"></i></button></form>
  </div></div></div>
</div>

<script>
const post=(u,p)=>fetch('${ctx}'+u,{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:new URLSearchParams(p)}).then(r=>r.json());
const load=(el)=>{el.innerHTML='<span class="spin"></span> Réflexion en cours...'};
async function sujets(){const o=document.getElementById('outSujets');load(o);
  o.textContent=(await post('/ai/api/sujets',{secteur:secteur.value,competences:comp.value,nombre:nb.value})).texte;}
async function mail(){const o=document.getElementById('outMail');load(o);
  o.textContent=(await post('/ai/api/email',{stageId:stageId.value,type:type.value})).texte;}
async function send(ev){ev.preventDefault();const t=msg.value.trim();if(!t)return;msg.value='';
  const box=document.getElementById('chat');
  box.insertAdjacentHTML('beforeend','<div class="msg user"></div>');box.lastChild.textContent=t;
  box.insertAdjacentHTML('beforeend','<div class="msg bot"><span class="spin"></span></div>');const b=box.lastChild;box.scrollTop=box.scrollHeight;
  b.textContent=(await post('/ai/api/chat',{message:t})).texte;box.scrollTop=box.scrollHeight;}
</script>
<%@ include file="../layout/footer.jspf" %>
