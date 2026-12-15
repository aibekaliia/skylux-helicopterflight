// Approximate, illustrative air routes. Not official aviation routes or landing permissions.
const START = [42.876, 74.604, "Bishkek (demo start point)"], ROUTES = {"1": [[42.877, 74.604, "Ala-Too Square"], [42.814, 74.627, "South Bishkek panorama"]], "2": [[42.565, 74.481, "Ala-Archa National Park"]], "3": [[42.461, 76.186, "Balykchy, Issyk-Kul"], [42.649, 77.082, "Cholpon-Ata"]], "4": [[42.155, 77.355, "Skazka Canyon"], [42.337, 78.233, "Jeti-Oguz"]], "5": [[42.152, 77.545, "Tamga"], [42.015, 77.61, "Barskoon Gorge"]], "6": [[41.84, 75.14, "Song-Kul Lake"]], "7": [[42.491, 78.394, "Karakol"], [42.318, 78.54, "Ala-Kul Lake"]], "8": [[42.649, 77.082, "Cholpon-Ata"], [42.491, 78.394, "Karakol"], [42.318, 78.54, "Ala-Kul Lake"], [41.84, 75.14, "Song-Kul Lake"]]};
(() => {
  const el = document.getElementById('map'), stops = ROUTES[el.dataset.tour];
  if (!stops || !window.L) { el.textContent = 'Map is not available.'; return; }
  const map = L.map(el, { scrollWheelZoom: false });
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 18, attribution: '&copy; OpenStreetMap contributors' }).addTo(map);
  const points = [START, ...stops];
  points.forEach((p, i) => L.circleMarker([p[0], p[1]], { radius: 8, color: '#111214', weight: 2, fillColor: '#C5A46D', fillOpacity: 1 })
    .addTo(map).bindPopup((i === 0 ? 'Start and finish: ' : i === points.length - 1 ? 'Final stop: ' : 'Stop: ') + p[2]));
  L.polyline(points.map(p => [p[0], p[1]]), { color: '#9c7c43', weight: 4 }).addTo(map);
  const last = points[points.length - 1], mid = [(last[0] + START[0]) / 2 - 0.08, (last[1] + START[1]) / 2];
  L.polyline([[last[0], last[1]], mid, [START[0], START[1]]], { color: '#111214', weight: 3, dashArray: '8 8' }).addTo(map);
  map.fitBounds(L.latLngBounds(points.map(p => [p[0], p[1]])), { padding: [40, 40] });
})();
