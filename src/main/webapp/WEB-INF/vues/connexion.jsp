<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Connexion</title>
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
      <h1>Connexion</h1>
      <p class="sous-titre">Connectez-vous pour accéder à votre agenda.</p>
      <% if (request.getAttribute("erreur") != null) { %>
      <div class="erreur">${erreur.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</div>
      <% } %>
      <form class="formulaire" method="post" action="${pageContext.request.contextPath}/contacts/connexion">
        <input type="hidden" name="retour" value="${empty retour ? '' : retour.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
        <div class="champ">
          <label for="login">Identifiant</label>
          <input type="text" id="login" name="login" required autocomplete="username" value="${empty login ? '' : login.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
        </div>
        <div class="champ">
          <label for="motDePasse">Mot de passe</label>
          <input type="password" id="motDePasse" name="motDePasse" required autocomplete="current-password">
        </div>
        <label class="case"><input type="checkbox" name="souvenir"> Se souvenir de moi (14 jours)</label>
        <div class="actions">
          <button class="btn" type="submit">Se connecter</button>
          <a href="${pageContext.request.contextPath}/contacts/inscription">Créer un compte</a>
        </div>
      </form>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
