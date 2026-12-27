<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="layout/auth-head.jspf" %>
<h1 class="auth-title">Connexion</h1>
<p class="text-muted mb-4">Accédez à votre espace de gestion des stages.</p>

<c:if test="${param.error == 'locked'}"><div class="alert alert-danger"><i class="bi bi-lock-fill me-2"></i>Trop de tentatives ou code incorrect. Réessayez dans 10 minutes.</div></c:if>
<c:if test="${param.error == 'google'}"><div class="alert alert-danger"><i class="bi bi-google me-2"></i>Connexion Google refusée : ce compte n'est pas autorisé. Contactez un administrateur.</div></c:if>
<c:if test="${param.error != null && param.error == ''}"><div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i>E-mail ou mot de passe incorrect.</div></c:if>
<c:if test="${param.logout != null}"><div class="alert alert-success"><i class="bi bi-check-circle-fill me-2"></i>Vous êtes déconnecté.</div></c:if>
<c:if test="${param.csrf != null}"><div class="alert alert-warning"><i class="bi bi-arrow-clockwise me-2"></i>Le formulaire a expiré. Veuillez vous reconnecter.</div></c:if>

<c:if test="${googleActif}">
  <a href="${ctx}/oauth2/authorization/google" class="google-btn">
    <svg width="20" height="20" viewBox="0 0 48 48"><path fill="#EA4335" d="M24 9.5c3.5 0 6.6 1.2 9.1 3.6l6.8-6.8C35.8 2.4 30.3 0 24 0 14.6 0 6.5 5.4 2.6 13.2l7.9 6.1C12.4 13.6 17.7 9.5 24 9.5z"/><path fill="#4285F4" d="M46.5 24.5c0-1.6-.1-3.1-.4-4.5H24v9h12.7c-.6 3-2.3 5.5-4.8 7.2l7.5 5.8c4.4-4.1 7.1-10.1 7.1-17.5z"/><path fill="#FBBC05" d="M10.5 28.7c-.5-1.5-.8-3-.8-4.7s.3-3.2.8-4.7l-7.9-6.1C.9 16.4 0 20.1 0 24s.9 7.6 2.6 10.8l7.9-6.1z"/><path fill="#34A853" d="M24 48c6.5 0 11.9-2.1 15.9-5.8l-7.5-5.8c-2.1 1.4-4.8 2.3-8.4 2.3-6.3 0-11.6-4.1-13.5-9.8l-7.9 6.1C6.5 42.6 14.6 48 24 48z"/></svg>
    Continuer avec Google</a>
  <div class="auth-divider"><span>ou avec votre e-mail</span></div>
</c:if>
<c:if test="${!googleActif}">
  <span class="google-btn disabled" title="Renseignez google.client-id et google.client-secret (voir README)">
    <svg width="20" height="20" viewBox="0 0 48 48"><path fill="#9aa0a6" d="M24 9.5c3.5 0 6.6 1.2 9.1 3.6l6.8-6.8C35.8 2.4 30.3 0 24 0 14.6 0 6.5 5.4 2.6 13.2l7.9 6.1C12.4 13.6 17.7 9.5 24 9.5z"/><path fill="#9aa0a6" d="M46.5 24.5c0-1.6-.1-3.1-.4-4.5H24v9h12.7c-.6 3-2.3 5.5-4.8 7.2l7.5 5.8c4.4-4.1 7.1-10.1 7.1-17.5z"/><path fill="#9aa0a6" d="M10.5 28.7c-.5-1.5-.8-3-.8-4.7s.3-3.2.8-4.7l-7.9-6.1C.9 16.4 0 20.1 0 24s.9 7.6 2.6 10.8l7.9-6.1z"/><path fill="#9aa0a6" d="M24 48c6.5 0 11.9-2.1 15.9-5.8l-7.5-5.8c-2.1 1.4-4.8 2.3-8.4 2.3-6.3 0-11.6-4.1-13.5-9.8l-7.9 6.1C6.5 42.6 14.6 48 24 48z"/></svg>
    Continuer avec Google <small class="ms-1">(non configuré)</small></span>
  <div class="auth-divider"><span>ou avec votre e-mail</span></div>
</c:if>

<form method="post" action="${ctx}/login" autocomplete="on">
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <div class="mb-3"><label class="form-label">Adresse e-mail</label>
    <input type="email" name="email" class="form-control" required autofocus autocomplete="username" placeholder="vous@exemple.com"></div>
  <div class="mb-4"><label class="form-label">Mot de passe</label>
    <input type="password" name="password" class="form-control" required autocomplete="current-password" placeholder="••••••••"></div>
  <button class="btn btn-im w-100 py-2"><i class="bi bi-box-arrow-in-right me-1"></i>Se connecter</button>
</form>
<p class="small text-muted mt-4 mb-0"><i class="bi bi-info-circle me-1"></i>Un code de vérification vous sera ensuite envoyé par e-mail.</p>
<%@ include file="layout/auth-foot.jspf" %>
</body></html>
