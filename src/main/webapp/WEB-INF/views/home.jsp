<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="layout/header.jspf" %>

<%-- ===== Bandeau d'accueil ===== --%>
<section class="hero">
  <h1>Bonjour, Responsable des stages</h1>
  <p>Voici l'essentiel de votre activité : <strong>${nbPropose}</strong> stage(s) à pourvoir et <strong>${sansStage}</strong> étudiant(s) en attente d'une affectation.</p>
  <div class="d-flex flex-wrap gap-2">
    <a href="${ctx}/stages/nouveau" class="btn btn-white"><i class="bi bi-plus-lg me-1"></i>Nouveau stage</a>
    <a href="${ctx}/ai" class="btn btn-glass"><i class="bi bi-stars me-1"></i>Demander à l'IA</a>
    <a href="${ctx}/stages/export.csv" class="btn btn-glass"><i class="bi bi-download me-1"></i>Export CSV</a>
  </div>
</section>

<%-- ===== KPI principaux ===== --%>
<div class="row g-3 mb-3">
  <div class="col-6 col-xl-3"><a href="${ctx}/etudiants" class="kpi k-violet">
    <div class="kpi-top"><div class="kpi-ico"><i class="bi bi-mortarboard-fill"></i></div></div>
    <div class="kpi-num stat-num">${nbEtudiants}</div><div class="kpi-label">Étudiants inscrits</div>
    <div class="kpi-foot"><span>Voir la liste</span><i class="bi bi-arrow-right"></i></div></a></div>
  <div class="col-6 col-xl-3"><a href="${ctx}/entreprises" class="kpi k-teal">
    <div class="kpi-top"><div class="kpi-ico"><i class="bi bi-buildings-fill"></i></div></div>
    <div class="kpi-num stat-num">${nbEntreprises}</div><div class="kpi-label">Entreprises partenaires</div>
    <div class="kpi-foot"><span>Voir les partenaires</span><i class="bi bi-arrow-right"></i></div></a></div>
  <div class="col-6 col-xl-3"><a href="${ctx}/stages" class="kpi k-rose">
    <div class="kpi-top"><div class="kpi-ico"><i class="bi bi-briefcase-fill"></i></div></div>
    <div class="kpi-num stat-num">${nbStages}</div><div class="kpi-label">Stages au total</div>
    <div class="kpi-foot"><span>Gérer les stages</span><i class="bi bi-arrow-right"></i></div></a></div>
  <div class="col-6 col-xl-3"><a href="${ctx}/etudiants" class="kpi k-amber">
    <div class="kpi-top"><div class="kpi-ico"><i class="bi bi-hourglass-split"></i></div></div>
    <div class="kpi-num stat-num">${sansStage}</div><div class="kpi-label">Étudiants sans stage en cours</div>
    <div class="kpi-foot"><span>À affecter</span><i class="bi bi-arrow-right"></i></div></a></div>
</div>

<%-- ===== Etat des stages ===== --%>
<div class="row g-3 mb-4">
  <div class="col-md-4"><a href="${ctx}/stages?etat=PROPOSE" class="mini m-amber">
    <span class="em"><i class="bi bi-lightbulb"></i></span><div class="flex-grow-1"><div class="n">${nbPropose}</div><div class="t">Stages proposés</div>
    <div class="bar"><span style="width:${nbStages > 0 ? nbPropose * 100 / nbStages : 0}%"></span></div></div></a></div>
  <div class="col-md-4"><a href="${ctx}/stages?etat=AFFECTE" class="mini m-blue">
    <span class="em"><i class="bi bi-arrow-up-right-circle"></i></span><div class="flex-grow-1"><div class="n">${nbAffecte}</div><div class="t">Stages en cours</div>
    <div class="bar"><span style="width:${nbStages > 0 ? nbAffecte * 100 / nbStages : 0}%"></span></div></div></a></div>
  <div class="col-md-4"><a href="${ctx}/stages?etat=TERMINE" class="mini m-green">
    <span class="em"><i class="bi bi-check-circle"></i></span><div class="flex-grow-1"><div class="n">${nbTermine}</div><div class="t">Stages terminés</div>
    <div class="bar"><span style="width:${nbStages > 0 ? nbTermine * 100 / nbStages : 0}%"></span></div></div></a></div>
</div>

<%-- ===== Graphiques + alertes ===== --%>
<div class="row g-3 mb-4">
  <div class="col-lg-4">
    <div class="card-im h-100"><div class="card-header-im"><span class="sec-title"><i class="bi bi-bar-chart me-2"></i>Répartition des stages</span></div>
      <div class="card-body-im"><canvas id="chEtat" height="230"></canvas></div></div>
  </div>
  <div class="col-lg-4">
    <div class="card-im h-100"><div class="card-header-im"><span class="sec-title"><i class="bi bi-buildings me-2"></i>Entreprises par secteur</span></div>
      <div class="card-body-im"><canvas id="chSecteur" height="230"></canvas></div></div>
  </div>
  <div class="col-lg-4">
    <div class="card-im h-100"><div class="card-header-im"><span class="sec-title"><i class="bi bi-bell me-2"></i>Alertes &amp; suivi</span></div>
      <div class="card-body-im">
        <div class="d-flex align-items-center justify-content-between mb-3">
          <div><div class="text-muted small fw-semibold">Note moyenne des stages</div>
            <div class="fs-3 fw-bold">
              <c:choose><c:when test="${moyenne != null}"><fmt:formatNumber value="${moyenne}" maxFractionDigits="1"/><span class="fs-6 text-muted">/20</span></c:when><c:otherwise>—</c:otherwise></c:choose></div></div>
        </div>
        <c:if test="${not empty aClore}">
          <div class="alert-pill"><span class="em"><i class="bi bi-clock"></i></span><div class="flex-grow-1 small"><strong>${fn:length(aClore)}</strong> stage(s) échu(s) à clôturer</div>
            <form method="post" action="${ctx}/stages/cloturer-echus"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/><button class="btn btn-warning btn-sm">Clôturer</button></form></div>
        </c:if>
        <h6 class="mt-3 mb-2 small text-uppercase text-muted fw-bold"><i class="bi bi-calendar-event me-1"></i>Se terminent sous 30 jours</h6>
        <c:forEach var="s" items="${finProche}">
          <a href="${ctx}/stages/${s.id}" class="list-item small"><i class="bi bi-flag me-2"></i><span class="flex-grow-1"><c:out value="${s.etudiant.nomComplet}"/></span><span class="text-muted">${s.dateFin}</span></a>
        </c:forEach>
        <c:if test="${empty finProche}"><div class="text-muted small ps-2">Rien d'urgent pour le moment.</div></c:if>
      </div></div>
  </div>
</div>

<%-- ===== Derniers stages ===== --%>
<div class="card-im">
  <div class="card-header-im"><span class="sec-title"><i class="bi bi-clock-history me-2"></i>Derniers stages</span><a href="${ctx}/stages" class="btn btn-soft btn-sm">Tout voir <i class="bi bi-arrow-right ms-1"></i></a></div>
  <div class="table-responsive"><table class="table table-im">
    <thead><tr><th>Sujet</th><th>Entreprise</th><th>Étudiant</th><th>État</th></tr></thead>
    <tbody>
    <c:forEach var="s" items="${recents}">
      <tr><td><a class="fw-semibold text-decoration-none text-body" href="${ctx}/stages/${s.id}"><c:out value="${s.sujet}"/></a></td>
        <td><c:out value="${s.entreprise.nom}"/></td>
        <td><c:out value="${s.etudiant != null ? s.etudiant.nomComplet : '—'}"/></td>
        <td><span class="badge-etat etat-${s.etat}">${s.etat.label}</span></td></tr>
    </c:forEach></tbody></table></div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
const css=n=>getComputedStyle(document.documentElement).getPropertyValue(n).trim();
function themeChart(){Chart.defaults.color=css('--muted');Chart.defaults.borderColor=css('--border');Chart.defaults.font.family="Inter";}
themeChart();
const centerText={id:'centerText',afterDraw(ch){if(ch.config.type!=='doughnut')return;const {ctx,chartArea:a}=ch;const x=(a.left+a.right)/2,y=(a.top+a.bottom)/2;
  ctx.save();ctx.textAlign='center';ctx.fillStyle=css('--text');ctx.font='800 34px "Plus Jakarta Sans"';ctx.fillText('${nbStages}',x,y+6);
  ctx.fillStyle=css('--muted');ctx.font='600 12px Inter';ctx.fillText('stages',x,y+26);ctx.restore();}};
const c1=new Chart(document.getElementById('chEtat'),{type:'doughnut',plugins:[centerText],
  data:{labels:['Proposés','Affectés','Terminés'],datasets:[{data:[${nbPropose},${nbAffecte},${nbTermine}],
    backgroundColor:['#f59e0b','#6366f1','#10b981'],borderWidth:0,hoverOffset:16,borderRadius:10,spacing:4}]},
  options:{cutout:'72%',animation:{animateRotate:true,duration:1300},plugins:{legend:{position:'bottom',labels:{usePointStyle:true,padding:16}}}}});
const c2=new Chart(document.getElementById('chSecteur'),{type:'bar',
  data:{labels:[<c:forEach var="e" items="${secteurs}" varStatus="v">'<c:out value="${e.key}"/>'${v.last?'':','}</c:forEach>],
        datasets:[{data:[<c:forEach var="e" items="${secteurs}" varStatus="v">${e.value}${v.last?'':','}</c:forEach>],
        backgroundColor:['#7c3aed','#0d9488','#e11d48','#ea580c','#2563eb','#059669'],borderRadius:12,borderSkipped:false}]},
  options:{animation:{duration:1300},plugins:{legend:{display:false}},scales:{y:{beginAtZero:true,ticks:{precision:0},grid:{color:css('--border')}},x:{grid:{display:false},ticks:{display:false}}}}});
window.addEventListener('themechange',function(){themeChart();c2.options.scales.y.grid.color=css('--border');c1.update();c2.update();});
</script>
<%@ include file="layout/footer.jspf" %>
