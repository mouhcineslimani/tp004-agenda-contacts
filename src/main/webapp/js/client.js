// Exemple de client : appelle l'API JSON du serveur et construit la page côté navigateur.
(function () {
  'use strict';

  var api = document.currentScript.dataset.api;
  var champ = document.getElementById('client-recherche');
  var liste = document.getElementById('client-liste');
  var compteur = document.getElementById('client-compteur');
  var etat = document.getElementById('client-etat');
  var brut = document.getElementById('client-json');
  var minuterie;
  var derniereRequete = 0;

  function charger(q) {
    var numero = ++derniereRequete; // ignore les réponses arrivées en retard
    etat.textContent = 'chargement…';
    // Le cookie de session part automatiquement avec fetch (même site)
    fetch(api + '?q=' + encodeURIComponent(q), { headers: { 'Accept': 'application/json' } })
      .then(function (reponse) {
        if (reponse.status === 401) { // session expirée
          window.location = api.replace('/api', '/connexion');
          throw new Error('non connecté');
        }
        if (!reponse.ok) { throw new Error('HTTP ' + reponse.status); }
        return reponse.json();
      })
      .then(function (contacts) {
        if (numero !== derniereRequete) { return; }
        afficher(contacts);
        brut.textContent = JSON.stringify(contacts, null, 2);
        etat.textContent = 'à jour';
      })
      .catch(function (erreur) {
        etat.textContent = 'erreur : ' + erreur.message;
      });
  }

  // textContent (et non innerHTML) : un nom contenant <script> reste du texte
  function afficher(contacts) {
    compteur.textContent = contacts.length;
    liste.textContent = '';
    contacts.forEach(function (c) {
      var li = document.createElement('li');

      var visuel;
      if (c.photo) {
        visuel = document.createElement('img');
        visuel.src = c.photo;
        visuel.alt = '';
      } else {
        visuel = document.createElement('span');
        visuel.textContent = c.nom.trim().charAt(0).toUpperCase();
      }
      visuel.className = 'avatar';

      var lien = document.createElement('a');
      lien.href = api.replace('/api', '/detail') + '?id=' + c.id;
      lien.textContent = c.nom;

      var info = document.createElement('small');
      info.textContent = [c.telephone, c.ville].filter(Boolean).join(' · ');

      li.append(visuel, lien, info);
      liste.appendChild(li);
    });
  }

  champ.addEventListener('input', function () {
    clearTimeout(minuterie); // attend 250 ms après la dernière frappe
    minuterie = setTimeout(function () { charger(champ.value); }, 250);
  });

  charger('');
})();
