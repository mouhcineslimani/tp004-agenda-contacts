<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Villes</title>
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
      <h1>Villes</h1>
      <p class="sous-titre">Nombre de contacts par ville.</p>
      <table>
        <thead><tr><th>Ville</th><th>Contacts</th></tr></thead>
        <tbody>
          <% for (java.util.Map.Entry<String, Integer> e : ((java.util.Map<String, Integer>) request.getAttribute("villes")).entrySet()) {
               pageContext.setAttribute("ville", e.getKey());
               pageContext.setAttribute("nb", e.getValue()); %>
          <tr>
            <td><a href="${pageContext.request.contextPath}/contacts/ville?nom=${ville.replace('%','%25').replace('&','%26').replace('+','%2B').replace('#','%23').replace(' ','%20')}">${ville.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;').replace("'",'&#39;')}</a></td>
            <td>${nb}</td>
          </tr>
          <% } %>
        </tbody>
      </table>
      <% if (((java.util.Map) request.getAttribute("villes")).isEmpty()) { %>
      <p class="vide">Aucune ville renseignée.</p>
      <% } %>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
