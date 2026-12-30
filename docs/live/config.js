// Alles, was du für deinen eigenen Live-Raum anpasst, steht hier.
// Geheimnisse gehören nicht in diese Datei. Der Raumcode steht beim Hoster als ROOM_KEY.
window.LIVE_RAUM = {
  name: 'Live-Raum',            // steht oben im Raum
  server: 'https://opensprings-live.onrender.com', // Adresse deines Servers, z. B. 'https://dein-raum.example.org'. Leer = dieselbe Adresse wie diese Seite.
  stun: 'stun.cloudflare.com:3478', // hilft Geräten, sich durch den Router zu finden. Der Betreiber sieht dabei IP-Adressen. Leer = nur im selben Netz.
  mittragen: true,              // Schalter „Mittragen“ ist beim Beitritt an und abschaltbar
  farben: { grund: '#FFF8EC', nacht: '#23255A', wasser: '#1387AD', hell: '#DFF3FA', licht: '#F2994A' }
};
