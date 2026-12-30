// Liest den Raum aus dem Teil hinter dem # und baut daraus die Knöpfe. Geschrieben wird nur über textContent und href.
(function () {
  'use strict';
  var room = '';
  try { room = decodeURIComponent(location.hash.slice(1)); } catch (e) { room = ''; }
  // Raumadresse (#name:server) oder Raum-ID (!id, mit oder ohne Server). Nichts anderes kommt in einen Link.
  var ok = /^#[^\s\/?&#<>"'\\]{1,200}:[^\s\/?&#<>"'\\]{1,200}$/.test(room) || /^![^\s\/?&#<>"'\\]{1,250}$/.test(room);
  if (!ok) { document.getElementById('fehler').hidden = false; return; }

  var path = room.charAt(0) === '#' ? 'r/' : 'roomid/';
  document.getElementById('app').href = 'matrix:' + path + encodeURIComponent(room.slice(1)).replace(/%3A/g, ':') + '?action=join';
  document.getElementById('web').href = '/#/room/' + encodeURIComponent(room).replace(/%3A/g, ':').replace(/%21/g, '!');
  document.getElementById('server').textContent = location.host;
  if (room.charAt(0) === '#') document.getElementById('raum').textContent = 'in den Raum ' + room.slice(1).split(':')[0];

  var ua = navigator.userAgent;
  var ios = /iPhone|iPad|iPod/.test(ua) || (/Macintosh/.test(ua) && navigator.maxTouchPoints > 1);
  var android = /Android/.test(ua);
  document.getElementById('android').hidden = !android;
  document.getElementById('ios').hidden = !ios;
  document.getElementById('hinweis').textContent =
    android ? 'Für Android passt zum Beispiel Element X.'
    : ios ? 'Für iPhone und iPad passt zum Beispiel Element X.'
    : 'Am Rechner geht es ohne Installation im Browser.';
  document.getElementById('inhalt').hidden = false;

  // Vom Rechner aufs Handy: ein QR-Code mit dem Link zu dieser Seite. Er entsteht hier im Browser, nichts geht nach außen.
  // Das "?laden" sagt der Seite auf dem Handy, dass zuerst die App zum Herunterladen kommen soll.
  if (!android && !ios && window.qrcode) {
    try {
      var link = location.origin + '/einladen?laden#' + encodeURIComponent(room).replace(/%3A/g, ':').replace(/%21/g, '!');
      var code = window.qrcode(0, 'M');
      code.addData(link);
      code.make();
      var n = code.getModuleCount(), d = '';
      for (var y = 0; y < n; y++) for (var x = 0; x < n; x++) if (code.isDark(y, x)) d += 'M' + (x + 4) + ' ' + (y + 4) + 'h1v1h-1z';
      var svg = document.getElementById('qr');
      svg.setAttribute('viewBox', '0 0 ' + (n + 8) + ' ' + (n + 8));
      var p = document.createElementNS('http://www.w3.org/2000/svg', 'path');
      p.setAttribute('d', d);
      p.setAttribute('fill', '#000');
      svg.appendChild(p);
      document.getElementById('scan').hidden = false;
    } catch (e) {}
  }
  // Wer über den Code kommt, will die App holen: dieser Abschnitt steht dann oben.
  if ((android || ios) && /^\?laden\b/.test(location.search)) {
    var neu = document.getElementById('neu');
    neu.parentNode.insertBefore(neu, document.getElementById('hat'));
  }

  // Die eigene App gibt es nur, wenn der Betreiber sie auf den Brunnen gelegt hat. Erst nachsehen, dann anbieten.
  if (android) {
    fetch('/opensprings.apk', { method: 'HEAD' }).then(function (answer) {
      if (!answer.ok) return;
      document.getElementById('apk').hidden = false;
      document.getElementById('apkhinweis').hidden = false;
      document.getElementById('hinweis').textContent = 'Am einfachsten ist die OpenSprings-App. Element X geht auch.';
    }).catch(function () {});
  }
})();
