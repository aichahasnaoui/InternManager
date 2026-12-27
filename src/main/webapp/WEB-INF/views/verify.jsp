<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="layout/auth-head.jspf" %>
<div class="text-center">
  <div class="otp-ico">🔐</div>
  <h1 class="auth-title">Vérification en 2 étapes</h1>
  <p class="text-muted">Saisissez le code à 6 chiffres envoyé à<br><strong><c:out value="${emailMasque}"/></strong></p>
</div>

<c:if test="${not empty error}"><div class="alert alert-danger py-2"><i class="bi bi-exclamation-triangle-fill me-2"></i>${error}</div></c:if>
<c:if test="${not empty success}"><div class="alert alert-success py-2"><i class="bi bi-check-circle-fill me-2"></i>${success}</div></c:if>
<c:if test="${modeDev}"><div class="alert alert-warning py-2 small"><i class="bi bi-terminal me-2"></i><strong>Mode développement :</strong> aucun serveur e-mail configuré, le code est affiché dans la console d'IntelliJ.</div></c:if>

<form method="post" action="${ctx}/verify">
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <input class="otp-input" name="code" inputmode="numeric" pattern="\d{6}" maxlength="6" autocomplete="one-time-code" placeholder="••••••" required autofocus>
  <div class="d-flex justify-content-between small text-muted mt-2 mb-3">
    <span><i class="bi bi-clock me-1"></i>Expire dans <strong id="chrono">--:--</strong></span>
    <span>${essaisRestants} essai(s) restant(s)</span></div>
  <button class="btn btn-im w-100 py-2"><i class="bi bi-shield-check me-1"></i>Valider</button>
</form>

<div class="d-flex justify-content-between align-items-center mt-4">
  <form method="post" action="${ctx}/verify/resend" class="m-0"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <button class="btn btn-soft btn-sm" id="resend" disabled><i class="bi bi-arrow-repeat me-1"></i><span id="resendTxt">Renvoyer le code</span></button></form>
  <form method="post" action="${ctx}/logout" class="m-0"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    <button class="btn btn-link btn-sm text-muted text-decoration-none">Annuler</button></form>
</div>
<script>
(function(){
  var left=${secondesRestantes}, wait=${secondesRenvoi};
  var c=document.getElementById('chrono'), b=document.getElementById('resend'), t=document.getElementById('resendTxt');
  function tick(){
    var m=Math.floor(left/60),s=left%60; c.textContent=(m<10?'0':'')+m+':'+(s<10?'0':'')+s;
    if(wait>0){t.textContent='Renvoyer dans '+wait+'s';b.disabled=true;}else{t.textContent='Renvoyer le code';b.disabled=false;}
    if(left>0)left--; if(wait>0)wait--;
  }
  tick(); setInterval(tick,1000);
})();
</script>
<%@ include file="layout/auth-foot.jspf" %>
</body></html>
