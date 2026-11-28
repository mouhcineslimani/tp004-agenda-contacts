<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Supprimer un contact</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <header class="barre">
    <div class="contenu">
      <a class="logo" href="${pageContext.request.contextPath}/contacts">Agenda<span>.</span></a>
      <nav class="menu">
        <a href="${pageContext.request.contextPath}/contacts">Contacts</a>
        <a href="${pageContext.request.contextPath}/contacts/villes">Villes</a>
        <a href="${pageContext.request.contextPath}/contacts/exporter">Exporter CSV</a>
        <a class="btn petit" href="${pageContext.request.contextPath}/contacts/nouveau">+ Nouveau contact</a>
      </nav>
    </div>
  </header>
  <main>
    <% if (request.getAttribute("flash") != null) { %>
    <div class="message" role="status">${flash.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</div>
    <% } %>
    <div class="carte">
      <div class="fiche">
        <% if (!((Contact) request.getAttribute("contact")).getPhoto().isEmpty()) { %><img class="avatar grand" src="${pageContext.request.contextPath}/contacts/photo?id=${contact.id}&v=${contact.photo}" alt=""><% } else { %><span class="avatar grand" aria-hidden="true"></span><% } %>
        <div>
          <h1 data-nom>${contact.nom.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</h1>
          <p class="sous-titre">${contact.ville.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</p>
        </div>
      </div>
      <p>Supprimer définitivement ce contact ? Cette action est irréversible.</p>
      <form class="confirmation" method="post" action="${pageContext.request.contextPath}/contacts/supprimer">
        <input type="hidden" name="id" value="${contact.id}">
        <div class="actions">
          <button class="btn danger" type="submit">Oui, supprimer</button>
          <a class="btn secondaire" href="${pageContext.request.contextPath}/contacts">Non, retour</a>
        </div>
      </form>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
