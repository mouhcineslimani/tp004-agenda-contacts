<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" import="java.util.List, ma.est.agenda.model.Contact" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Exemple client</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <header class="barre">
    <div class="contenu">
      <a class="logo" href="${pageContext.request.contextPath}/contacts">Agenda<span>.</span></a>
      <%@ include file="menu.jspf" %>
    </div>
  </header>
  <main>
    <div class="carte">
      <h1>Exemple de partie client</h1>
      <p class="sous-titre">
        Cette page ne reçoit pas la liste en HTML : le navigateur appelle
        <code>${pageContext.request.contextPath}/contacts/api</code> avec <code>fetch()</code>, reçoit du JSON et construit la liste en JavaScript.
      </p>
      <div class="recherche">
        <input type="text" id="client-recherche" placeholder="Rechercher (appel à l'API à chaque frappe)…">
      </div>
      <p class="compteur"><span id="client-compteur">…</span> contact(s) — <span id="client-etat"></span></p>
      <ul class="liste-client" id="client-liste"></ul>
      <details>
        <summary>Voir le JSON reçu</summary>
        <pre id="client-json" class="json"></pre>
      </details>
    </div>
  </main>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
  <script src="${pageContext.request.contextPath}/js/client.js" data-api="${pageContext.request.contextPath}/contacts/api"></script>
</body>
</html>
