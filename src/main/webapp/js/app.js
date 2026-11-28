(function () {
  'use strict';

  // Couleur stable pour chaque nom (même nom = même couleur)
  var COULEURS = ['#4f46e5', '#0891b2', '#059669', '#d97706', '#db2777', '#7c3aed', '#dc2626', '#0d9488'];

  function initiales(nom) {
    var mots = nom.trim().split(/\s+/);
    var lettres = mots[0].charAt(0) + (mots.length > 1 ? mots[mots.length - 1].charAt(0) : '');
    return lettres.toUpperCase();
  }

  function couleur(nom) {
    var h = 0;
    for (var i = 0; i < nom.length; i++) { h = (h * 31 + nom.charCodeAt(i)) >>> 0; }
    return COULEURS[h % COULEURS.length];
  }

  // 1. Avatars : initiales calculées depuis le nom affiché à côté
  document.querySelectorAll('span.avatar').forEach(function (a) {
    var source = a.parentElement.querySelector('[data-nom]');
    if (!source) { return; }
    var nom = source.textContent;
    a.textContent = initiales(nom);
    a.style.background = couleur(nom);
  });

  // 2. Filtre en direct pendant la frappe (le formulaire reste utilisable sans JS)
  var champ = document.getElementById('recherche');
  var lignes = document.querySelectorAll('tbody tr');
  var compteur = document.getElementById('compteur');
  var vide = document.getElementById('aucun-resultat');

  if (champ && lignes.length) {
    champ.addEventListener('input', function () {
      var q = champ.value.trim().toLowerCase();
      var visibles = 0;
      lignes.forEach(function (tr) {
        var ok = tr.textContent.toLowerCase().indexOf(q) !== -1;
        tr.classList.toggle('cache', !ok);
        if (ok) { visibles++; }
      });
      if (compteur) { compteur.textContent = visibles; }
      if (vide) { vide.classList.toggle('cache', visibles !== 0); }
    });
  }

  // 3. Premier champ du formulaire sélectionné automatiquement
  var premier = document.querySelector('form.formulaire input[type="text"]');
  if (premier) {
    premier.focus();
    premier.setSelectionRange(premier.value.length, premier.value.length);
  }

  // 4. Un seul clic sur "Enregistrer" / "Oui, supprimer"
  document.querySelectorAll('form.formulaire, form.confirmation').forEach(function (f) {
    f.addEventListener('submit', function () {
      var b = f.querySelector('button[type="submit"]');
      if (b) { b.disabled = true; }
    });
  });

  // 7. Photo : aperçu immédiat + contrôle du type et de la taille avant l'envoi
  var fichier = document.getElementById('photo');
  var apercu = document.getElementById('apercu');
  var erreurPhoto = document.getElementById('erreur-photo');
  if (fichier && apercu) {
    var initial = apercu.getAttribute('src');
    fichier.addEventListener('change', function () {
      var f = fichier.files[0];
      erreurPhoto.classList.add('cache');
      if (!f) {
        if (initial) { apercu.src = initial; } else { apercu.classList.add('cache'); }
        return;
      }
      var types = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
      if (types.indexOf(f.type) === -1 || f.size > 2 * 1024 * 1024) {
        erreurPhoto.textContent = types.indexOf(f.type) === -1
          ? 'Format non supporté (JPEG, PNG, GIF ou WebP).'
          : 'Image trop grande (2 Mo maximum).';
        erreurPhoto.classList.remove('cache');
        fichier.value = '';
        return;
      }
      apercu.src = URL.createObjectURL(f);
      apercu.classList.remove('cache');
    });
  }

  // 5. Message flash : disparaît après quelques secondes
  var message = document.querySelector('.message');
  if (message) {
    setTimeout(function () {
      message.classList.add('disparait');
      setTimeout(function () { message.remove(); }, 400);
    }, 3500);
  }

  // 6. Tri en cliquant sur les en-têtes (nom, téléphone, ville)
  var table = document.querySelector('table');
  var entetes = table ? table.querySelectorAll('thead th') : [];
  entetes.forEach(function (th, colonne) {
    if (th.textContent.trim() === '' || !table.querySelector('tbody td.nom')) { return; }
    th.classList.add('triable');
    th.addEventListener('click', function () {
      var asc = !th.classList.contains('asc');
      entetes.forEach(function (autre) { autre.classList.remove('asc', 'desc'); });
      th.classList.add(asc ? 'asc' : 'desc');
      var corps = table.querySelector('tbody');
      var rangees = Array.prototype.slice.call(corps.querySelectorAll('tr'));
      rangees.sort(function (a, b) {
        var x = a.children[colonne].textContent.trim();
        var y = b.children[colonne].textContent.trim();
        return (asc ? 1 : -1) * x.localeCompare(y, 'fr', { numeric: true, sensitivity: 'base' });
      });
      rangees.forEach(function (tr) { corps.appendChild(tr); });
    });
  });
})();
