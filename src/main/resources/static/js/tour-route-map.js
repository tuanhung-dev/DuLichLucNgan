(() => {
    const mapEl = document.getElementById("tour-route-map");
    const dataEl = document.getElementById("tour-route-stops-data");
    if (!mapEl || !dataEl || typeof window.L === "undefined") return;

    let stops = [];
    try {
        stops = JSON.parse(dataEl.textContent || "[]");
    } catch (err) {
        return;
    }
    if (!Array.isArray(stops) || !stops.length) return;

    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const CHU_CENTER = { lat: 21.3742, lng: 106.5630, label: "Trung tâm Chũ (QL31)" };

    function haversineKm(lat1, lng1, lat2, lng2) {
        const toRad = Math.PI / 180;
        const dLat = (lat2 - lat1) * toRad;
        const dLng = (lng2 - lng1) * toRad;
        const a = Math.sin(dLat / 2) ** 2
            + Math.cos(lat1 * toRad) * Math.cos(lat2 * toRad) * Math.sin(dLng / 2) ** 2;
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    const map = window.L.map(mapEl, {
        scrollWheelZoom: false,
        zoomControl: true
    });

    window.L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 18,
        attribution: "&copy; OpenStreetMap contributors"
    }).addTo(map);

    const centerIcon = window.L.divIcon({
        className: "tour-route-pin tour-route-pin-origin",
        html: "<span>Chũ</span>",
        iconSize: [38, 24],
        iconAnchor: [19, 12]
    });
    window.L.marker([CHU_CENTER.lat, CHU_CENTER.lng], { icon: centerIcon })
        .addTo(map)
        .bindPopup("<strong>Trung tâm Chũ (QL31)</strong><br>Điểm kết nối chính đi các tuyến vườn đồi &amp; hồ Lục Ngạn.");

    const routePoints = [[CHU_CENTER.lat, CHU_CENTER.lng]];
    const markers = [];

    stops.forEach((stop, idx) => {
        const coord = [stop.lat, stop.lng];
        routePoints.push(coord);
        const km = haversineKm(CHU_CENTER.lat, CHU_CENTER.lng, stop.lat, stop.lng);
        const kmText = km < 1 ? `${Math.max(100, Math.round(km * 1000))} m` : `${km.toFixed(1)} km`;
        const dirUrl = `https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=${CHU_CENTER.lat}%2C${CHU_CENTER.lng}%3B${stop.lat.toFixed(5)}%2C${stop.lng.toFixed(5)}`;

        const icon = window.L.divIcon({
            className: "tour-route-pin",
            html: `<span>${stop.stepNumber}</span>`,
            iconSize: [30, 30],
            iconAnchor: [15, 15]
        });

        const popupHtml = `
            <div style="min-width:190px;font-family:inherit;">
                <small style="color:#8c242f;font-weight:700;">Chặng ${stop.stepNumber} · Ngày ${stop.day}</small>
                <div style="font-weight:700;margin:.18rem 0;color:#1d3b2a;">${escapeHtml(stop.destinationTitle)}</div>
                <div style="font-size:.84rem;color:#525b54;">${escapeHtml(stop.area || "")} · Cách Chũ ~${kmText}</div>
                <div style="margin-top:.4rem;display:flex;gap:.65rem;flex-wrap:wrap;font-size:.84rem;">
                    <a href="/dia-diem/${encodeURIComponent(stop.destinationSlug)}" style="color:#1f5135;font-weight:600;">Xem điểm đến →</a>
                    <a href="${dirUrl}" target="_blank" rel="noopener noreferrer" style="color:#8c242f;">Chỉ đường ↗</a>
                </div>
            </div>`;

        const marker = window.L.marker(coord, { icon }).addTo(map).bindPopup(popupHtml);
        markers.push({ marker, coord, idx });
    });

    if (routePoints.length > 1) {
        window.L.polyline(routePoints, {
            color: "#1f5135",
            weight: 3.5,
            opacity: 0.82,
            dashArray: "8 8"
        }).addTo(map);
    }

    const bounds = window.L.latLngBounds(routePoints);
    map.fitBounds(bounds.pad(0.22), { maxZoom: 13 });

    const buttons = Array.from(document.querySelectorAll("[data-route-stop-index]"));
    function focusStop(idx) {
        const target = markers[idx];
        if (!target) return;
        buttons.forEach(btn => btn.classList.toggle("is-active", Number(btn.dataset.routeStopIndex) === idx));
        map.flyTo(target.coord, 13, { animate: !reducedMotion, duration: 0.75 });
        target.marker.openPopup();
    }

    buttons.forEach(btn => {
        btn.addEventListener("click", () => focusStop(Number(btn.dataset.routeStopIndex)));
    });

    const resetBtn = document.querySelector("[data-route-fit-all]");
    if (resetBtn) {
        resetBtn.addEventListener("click", () => {
            buttons.forEach(btn => btn.classList.remove("is-active"));
            map.fitBounds(bounds.pad(0.22), { animate: !reducedMotion, maxZoom: 13 });
        });
    }

    function escapeHtml(str) {
        return String(str).replace(/[&<>"']/g, ch => ({
            "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;"
        })[ch]);
    }
})();
