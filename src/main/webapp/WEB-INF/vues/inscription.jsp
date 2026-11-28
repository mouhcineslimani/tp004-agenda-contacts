<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Inscription</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <header class="barre">
    <div class="contenu">
      <a class="logo" href="${pageContext.request.contextPath}/contacts">Agenda<span>.</span></a>
    </div>
  </header>
  <main class="auth">
    <% if (request.getAttribute("flash") != null) { %>
    <div class="message" role="status">${flash.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</div>
    <% } %>
    <div class="carte">
      <h1>Créer un compte</h1>
      <p class="sous-titre">8 caractères minimum pour le mot de passe.</p>
      <% if (request.getAttribute("erreur") != null) { %>
      <div class="erreur">${erreur.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</div>
      <% } %>
      <form class="formulaire" method="post" action="${pageContext.request.contextPath}/contacts/inscription">
        <div class="champ">
          <label for="login">Identifiant</label>
          <input type="text" id="login" name="login" required autocomplete="username" value="${empty login ? '' : login.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
          <p class="aide">3 à 30 caractères : lettres, chiffres, point, tiret, souligné.</p>
        </div>
        <div class="champ">
          <label for="motDePasse">Mot de passe</label>
          <input type="password" id="motDePasse" name="motDePasse" required minlength="8" autocomplete="new-password">
        </div>
        <div class="champ">
          <label for="confirmation">Confirmer le mot de passe</label>
          <input type="password" id="confirmation" name="confirmation" required minlength="8" autocomplete="new-password">
        </div>
        <div class="actions">
          <button class="btn" type="submit">Créer le compte</button>
          <a href="${pageContext.request.contextPath}/contacts/connexion">J'ai déjà un compte</a>
        </div>
      </form>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
