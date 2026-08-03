/* CGS Folien-Helfer.
   Stamp-Dock: zeigt den Pruefvermerk (.stamp) der aktuellen Folie viewport-fix
   in der Footer-Zeile an — rechts vom Footer-Text, links der Navigations-Icons.
   Die .stamp-Divs in den Folien sind reine Datentraeger (per CSS ausgeblendet). */
(function () {
    var dock = document.createElement('div');
    dock.className = 'stamp-dock';
    document.body.appendChild(dock);

    /* Zweites Dock: Herkunfts-/Arbeitsvermerk (.mark), unten links. */
    var markDock = document.createElement('div');
    markDock.className = 'mark-dock';
    document.body.appendChild(markDock);

    /* Deck-Navigation oben rechts (Logo sitzt oben links):
       1) zur ersten Folie dieses Kapitels, 2) zur Startseite / alle Kapitel.
       Global injiziert, damit alle Decks dieselben Buttons haben. */
    var nav = document.createElement('div');
    nav.className = 'deck-nav';
    nav.innerHTML =
        '<a class="deck-nav-btn" id="cgs-deck-home" href="#/0" title="Zur ersten Folie dieses Kapitels"><i class="las la-home"></i></a>' +
        '<a class="deck-nav-btn" href="../../" title="Alle Kapitel — Startseite"><i class="las la-th-large"></i></a>';
    document.body.appendChild(nav);
    var homeBtn = document.getElementById('cgs-deck-home');
    if (homeBtn) homeBtn.addEventListener('click', function (e) {
        if (window.Reveal && Reveal.slide) { e.preventDefault(); Reveal.slide(0, 0); }
    });

    function update(slide) {
        var s = slide && slide.querySelector('.stamp');
        if (s) {
            dock.innerHTML = s.innerHTML;
            dock.style.display = 'block';
        } else {
            dock.innerHTML = '';
            dock.style.display = 'none';
        }

        var m = slide && slide.querySelector('.mark');
        if (m) {
            markDock.innerHTML = m.innerHTML;
            markDock.style.display = 'block';
        } else {
            markDock.innerHTML = '';
            markDock.style.display = 'none';
        }
    }

    if (window.Reveal && Reveal.on) {
        Reveal.on('ready', function (e) { update(e.currentSlide); });
        Reveal.on('slidechanged', function (e) { update(e.currentSlide); });
    }
})();
