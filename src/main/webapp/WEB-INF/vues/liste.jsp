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
      <div class="entete-liste">
        <div>
          <h1>${titre.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</h1>
          <span class="compteur"><span id="compteur">${contacts.size()}</span> contact(s)</span>
        </div>
      </div>

      <form class="recherche" method="get" action="${pageContext.request.contextPath}/contacts/rechercher">
        <input type="text" id="recherche" name="q" value="${empty recherche ? '' : recherche.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}" placeholder="Rechercher un nom, un téléphone, une ville…">
        <button class="btn" type="submit">Rechercher</button>
        <a class="btn secondaire" href="${pageContext.request.contextPath}/contacts">Tout afficher</a>
      </form>

      <table>
        <thead>
          <tr><th>Nom</th><th>Téléphone</th><th>Ville</th><th></th></tr>
        </thead>
        <tbody>
          <% for (Contact c : (List<Contact>) request.getAttribute("contacts")) {
               pageContext.setAttribute("c", c); %>
          <tr>
            <td class="nom"><% if (!c.getPhoto().isEmpty()) { %><img class="avatar" src="${pageContext.request.contextPath}/contacts/photo?id=${c.id}&v=${c.photo}" alt=""><% } else { %><span class="avatar" aria-hidden="true"></span><% } %><a data-nom href="${pageContext.request.contextPath}/contacts/detail?id=${c.id}">${c.nom.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</a></td>
            <td>${c.telephone.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</td>
            <td><a href="${pageContext.request.contextPath}/contacts/ville?nom=${c.ville.replace('%','%25').replace('&','%26').replace('+','%2B').replace('#','%23').replace(' ','%20')}">${c.ville.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</a></td>
            <td class="liens">
              <a href="${pageContext.request.contextPath}/contacts/modifier?id=${c.id}">Modifier</a>
              <a class="lien-danger" href="${pageContext.request.contextPath}/contacts/supprimer?id=${c.id}">Supprimer</a>
            </td>
          </tr>
          <% } %>
        </tbody>
      </table>
      <p id="aucun-resultat" class="vide<% if (!((List<Contact>) request.getAttribute("contacts")).isEmpty()) { %> cache<% } %>">Aucun contact trouvé.</p>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
