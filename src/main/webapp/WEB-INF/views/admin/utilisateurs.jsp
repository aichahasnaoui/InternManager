<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../layout/header.jspf" %>
<div class="mb-4"><h1 class="page-title">Utilisateurs 🔑</h1>
  <p class="page-sub">Seules les personnes listées ici peuvent se connecter (avec Google ou par mot de passe).</p></div>

<div class="row g-3">
  <div class="col-lg-4"><div class="card-im"><div class="card-header-im">Autoriser un utilisateur</div><div class="card-body-im">
    <form method="post" action="${ctx}/admin/utilisateurs/save">
      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
      <div class="mb-3"><label class="form-label">E-mail (Google ou local)</label><input type="email" name="email" class="form-control" required placeholder="prenom.nom@gmail.com"></div>
      <div class="mb-3"><label class="form-label">Nom</label><input name="nom" class="form-control" required></div>
      <div class="mb-3"><label class="form-label">Rôle</label>
        <select name="role" class="form-select"><c:forEach var="r" items="${roles}"><option value="${r}">${r.label}</option></c:forEach></select></div>
      <div class="mb-3"><label class="form-label">Mot de passe <span class="text-muted fw-normal">(facultatif)</span></label>
        <input type="password" name="motDePasse" class="form-control" autocomplete="new-password" placeholder="Vide = connexion Google uniquement">
        <div class="form-text">8 caractères minimum, avec lettre et chiffre.</div></div>
      <button class="btn btn-im w-100"><i class="bi bi-person-plus me-1"></i>Ajouter</button>
    </form></div></div></div>

  <div class="col-lg-8"><div class="card-im"><div class="card-header-im">Comptes autorisés</div>
    <div class="table-responsive"><table class="table table-im">
      <thead><tr><th>Utilisateur</th><th>Rôle</th><th>Connexion</th><th>Statut</th><th class="text-end">Actions</th></tr></thead><tbody>
      <c:forEach var="u" items="${utilisateurs}"><tr>
        <td><div class="d-flex align-items-center gap-3"><div class="avatar">${u.initiales}</div>
          <div><strong><c:out value="${u.nom}"/></strong><div class="small text-muted"><c:out value="${u.email}"/></div></div></div></td>
        <td><span class="chip">${u.role.label}</span></td>
        <td class="small"><c:choose><c:when test="${u.googleSeulement}"><i class="bi bi-google"></i> Google</c:when><c:otherwise><i class="bi bi-key"></i> Mot de passe + Google</c:otherwise></c:choose></td>
        <td><span class="badge-etat ${u.actif ? 'etat-TERMINE' : 'etat-PROPOSE'}">${u.actif ? 'Actif' : 'Désactivé'}</span></td>
        <td class="text-end"><div class="d-inline-flex align-items-center gap-2">
          <form class="d-inline" method="post" action="${ctx}/admin/utilisateurs/${u.id}/activer"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn-icon toggle" title="Activer / désactiver"><i class="bi bi-power"></i></button></form>
          <form class="d-inline" method="post" action="${ctx}/admin/utilisateurs/${u.id}/supprimer" onsubmit="return confirm('Supprimer cet utilisateur ?')"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn-icon danger" title="Supprimer"><i class="bi bi-trash"></i></button></form>
        </div></td></tr></c:forEach></tbody></table></div></div></div>
</div>
<%@ include file="../layout/footer.jspf" %>
