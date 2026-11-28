<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${titre.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</title>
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
      <h1>${titre.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</h1>
      <p class="sous-titre">Le nom est obligatoire.</p>
      <% if (request.getAttribute("erreur") != null) { %>
      <div class="erreur">${erreur.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</div>
      <% } %>
      <form class="formulaire" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/contacts/${cible}">
        <% if (((Contact) request.getAttribute("contact")).getId() != 0) { %>
        <input type="hidden" name="id" value="${contact.id}">
        <% } %>
        <div class="champ">
          <label for="nom">Nom</label>
          <input type="text" id="nom" name="nom" required value="${contact.nom.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
        </div>
        <div class="champ">
          <label for="telephone">Téléphone</label>
          <input type="text" id="telephone" name="telephone" value="${contact.telephone.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
        </div>
        <div class="champ">
          <label for="ville">Ville</label>
          <input type="text" id="ville" name="ville" value="${contact.ville.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}">
        </div>
        <div class="champ">
          <label for="photo">Photo</label>
          <div class="photo-champ">
            <% if (!((Contact) request.getAttribute("contact")).getPhoto().isEmpty()) { %>
            <img class="avatar grand" id="apercu" src="${pageContext.request.contextPath}/contacts/photo?id=${contact.id}&v=${contact.photo}" alt="">
            <% } else { %>
            <img class="avatar grand cache" id="apercu" alt="">
            <% } %>
            <div>
              <input type="file" id="photo" name="photo" accept="image/jpeg,image/png,image/gif,image/webp">
              <p class="aide">JPEG, PNG, GIF ou WebP — 2 Mo maximum.</p>
              <% if (!((Contact) request.getAttribute("contact")).getPhoto().isEmpty()) { %>
              <label class="case"><input type="checkbox" name="supprimerPhoto"> Supprimer la photo actuelle</label>
              <% } %>
              <p class="erreur cache" id="erreur-photo"></p>
            </div>
          </div>
        </div>
        <div class="actions">
          <button class="btn" type="submit">Enregistrer</button>
          <a class="btn secondaire" href="${pageContext.request.contextPath}/contacts">Annuler</a>
        </div>
      </form>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
