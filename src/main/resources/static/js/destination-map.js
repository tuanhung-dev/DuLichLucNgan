(function () {
    "use strict";

    var reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

    var CHU_CENTER = {
        lat: 21.3742,
        lng: 106.5630,
        label: "Trung tâm Chũ (QL31)"
    };

    var CATEGORY_COLORS = {
        "canh-quan": "#1d6b52",
        "vuon-cay": "#b83227",
        "lang-nghe": "#9b5d16",
        "di-tich": "#5e427e",
        "van-hoa": "#1d5a87"
    };

    function colorFor(code) {
        return CATEGORY_COLORS[code] || "#1f6e50";
    }

    function readPins(scriptId) {
        var el = document.getElementById(scriptId);
        if (!el) {
            return [];
        }
        try {
            var parsed = JSON.parse(el.textContent || "[]");
            return Array.isArray(parsed) ? parsed : [];
        } catch (err) {
            return [];
        }
    }

    function el(tag, className, text) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        if (text !== undefined && text !== null) {
            node.textContent = text;
        }
        return node;
    }

    function haversineKm(lat1, lng1, lat2, lng2) {
        var toRad = Math.PI / 180;
        var dLat = (lat2 - lat1) * toRad;
        var dLng = (lng2 - lng1) * toRad;
        var a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1 * toRad) * Math.cos(lat2 * toRad)
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371 * c;
    }

    function formatDistanceKm(km) {
        if (!isFinite(km)) {
            return null;
        }
        if (km < 1) {
            return Math.max(100, Math.round(km * 1000)) + " m";
        }
        return km.toFixed(1) + " km";
    }

    function buildDirectionsUrl(origin, pin) {
        if (origin && isFinite(origin.lat) && isFinite(origin.lng)) {
            return "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route="
                    + origin.lat.toFixed(5) + "%2C" + origin.lng.toFixed(5) + "%3B"
                    + pin.lat.toFixed(5) + "%2C" + pin.lng.toFixed(5);
        }
        return "https://www.openstreetmap.org/?mlat=" + pin.lat.toFixed(5)
                + "&mlon=" + pin.lng.toFixed(5)
                + "#map=14/" + pin.lat.toFixed(5) + "/" + pin.lng.toFixed(5);
    }

    function buildPopupNode(pin, origin) {
        var box = el("div", "destination-leaflet-popup");
        var badge = el("span", "destination-popup-cat", pin.categoryLabel);
        badge.style.color = colorFor(pin.categoryCode);
        box.appendChild(badge);
        box.appendChild(el("strong", "destination-popup-title", pin.title));
        box.appendChild(el("p", "destination-popup-area", pin.area));
        if (origin) {
            var km = haversineKm(origin.lat, origin.lng, pin.lat, pin.lng);
            box.appendChild(el("p", "destination-popup-distance",
                    "Cách " + origin.label + ": ~" + formatDistanceKm(km)));
        }
        var link = el("a", "text-link", "Xem hồ sơ địa điểm →");
        link.href = pin.url;
        box.appendChild(link);
        return box;
    }

    function updatePreview(previewEl, pin, animate, origin) {
        if (!previewEl || !pin) {
            return;
        }
        previewEl.replaceChildren();
        if (pin.imagePath) {
            var media = el("div", "destination-map-preview-media");
            var img = document.createElement("img");
            img.src = pin.imagePath;
            img.alt = pin.title;
            img.width = 640;
            img.height = 420;
            img.loading = "lazy";
            media.appendChild(img);
            previewEl.appendChild(media);
        }
        var copy = el("div", "destination-map-preview-copy");
        var cat = el("span", "destination-map-preview-cat", pin.categoryLabel);
        cat.style.setProperty("--pin-color", colorFor(pin.categoryCode));
        copy.appendChild(cat);
        copy.appendChild(el("h3", null, pin.title));
        var area = el("p", "destination-map-preview-area", pin.area);
        copy.appendChild(area);
        if (pin.bestSeason) {
            copy.appendChild(el("p", "destination-map-preview-season", "Mùa đẹp nhất: " + pin.bestSeason));
        }
        if (pin.idealHours) {
            copy.appendChild(el("p", "destination-map-preview-hours", "Khung giờ gợi ý: " + pin.idealHours));
        }
        if (origin && isFinite(origin.lat) && isFinite(origin.lng)) {
            var distKm = haversineKm(origin.lat, origin.lng, pin.lat, pin.lng);
            var distLine = el("p", "destination-map-preview-distance",
                    "Khoảng cách từ " + origin.label + ": ~" + formatDistanceKm(distKm) + " (đường chim bay)");
            copy.appendChild(distLine);
        } else if (pin.distanceFromCenter) {
            copy.appendChild(el("p", "destination-map-preview-distance", "Khoảng cách: " + pin.distanceFromCenter));
        }
        copy.appendChild(el("p", "destination-map-preview-summary", pin.summary));
        var coords = el("p", "destination-map-preview-coords",
                pin.lat.toFixed(4) + "° B, " + pin.lng.toFixed(4) + "° Đ");
        copy.appendChild(coords);

        var actions = el("div", "destination-map-preview-actions");
        var cta = el("a", "site-button site-button-primary", "Xem hồ sơ chi tiết →");
        cta.href = pin.url;
        actions.appendChild(cta);

        var dirLink = el("a", "text-link destination-map-dir-link", "Chỉ đường trên OpenStreetMap ↗");
        dirLink.href = buildDirectionsUrl(origin || CHU_CENTER, pin);
        dirLink.target = "_blank";
        dirLink.rel = "noopener noreferrer";
        actions.appendChild(dirLink);

        copy.appendChild(actions);
        previewEl.appendChild(copy);

        previewEl.classList.remove("is-updating");
        if (animate && !reducedMotion.matches) {
            void previewEl.offsetWidth;
            previewEl.classList.add("is-updating");
        }
    }

    function renderLeaflet(canvas, pins, mode, onSelect, getOrigin) {
        var map = window.L.map(canvas, {
            scrollWheelZoom: false,
            zoomAnimation: !reducedMotion.matches,
            fadeAnimation: !reducedMotion.matches,
            markerZoomAnimation: !reducedMotion.matches
        });
        window.L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 18,
            attribution: "&copy; OpenStreetMap"
        }).addTo(map);

        var markers = {};
        var bounds = [];
        var selectionRing = null;
        var originMarker = null;

        function highlightPin(pin) {
            if (selectionRing) {
                map.removeLayer(selectionRing);
            }
            var color = colorFor(pin.categoryCode);
            selectionRing = window.L.circleMarker([pin.lat, pin.lng], {
                radius: mode === "detail" ? 19 : 16,
                color: color,
                fillColor: color,
                weight: 2,
                fillOpacity: 0.22,
                interactive: false,
                className: "map-selection-ring"
            }).addTo(map);
            selectionRing.bringToBack();
        }

        pins.forEach(function (pin) {
            var color = colorFor(pin.categoryCode);
            var marker = window.L.circleMarker([pin.lat, pin.lng], {
                radius: mode === "detail" ? 11 : 9,
                color: "#ffffff",
                weight: 2.5,
                fillColor: color,
                fillOpacity: 0.94
            }).addTo(map);

            marker.bindPopup(function () {
                return buildPopupNode(pin, getOrigin());
            }, { autoPan: false });
            marker.bindTooltip(pin.title, { direction: "top", offset: [0, -8] });
            marker.on("click", function () {
                onSelect(pin, false);
            });
            markers[pin.slug] = { marker: marker, pin: pin };
            bounds.push([pin.lat, pin.lng]);
        });

        if (pins.length === 1 || mode === "detail") {
            map.setView([pins[0].lat, pins[0].lng], 13);
        } else if (bounds.length > 1) {
            map.fitBounds(bounds, { padding: [36, 36], maxZoom: 13 });
        }

        return {
            focusSlug: function (slug, shouldPan) {
                var entry = markers[slug];
                if (entry) {
                    highlightPin(entry.pin);
                    if (shouldPan) {
                        map.stop();
                        map.panTo(entry.marker.getLatLng(), { animate: !reducedMotion.matches });
                        entry.marker.openPopup();
                    }
                }
            },
            setOrigin: function (origin) {
                if (originMarker) {
                    map.removeLayer(originMarker);
                    originMarker = null;
                }
                if (origin && isFinite(origin.lat) && isFinite(origin.lng)) {
                    originMarker = window.L.circleMarker([origin.lat, origin.lng], {
                        radius: 8,
                        color: "#111827",
                        weight: 2.5,
                        fillColor: "#f59e0b",
                        fillOpacity: 0.95
                    }).addTo(map);
                    originMarker.bindTooltip("Điểm mốc: " + origin.label, { direction: "top", offset: [0, -8] });
                }
            }
        };
    }

    function renderSvgFallback(canvas, pins, mode, onSelect) {
        var SVG_NS = "http://www.w3.org/2000/svg";
        var minLat = 21.30, maxLat = 21.58;
        var minLng = 106.46, maxLng = 106.65;
        var width = 680, height = 420;

        function project(lat, lng) {
            var x = 60 + ((lng - minLng) / (maxLng - minLng)) * (width - 120);
            var y = height - 55 - ((lat - minLat) / (maxLat - minLat)) * (height - 110);
            return { x: Math.max(36, Math.min(width - 36, x)), y: Math.max(36, Math.min(height - 36, y)) };
        }

        var svg = document.createElementNS(SVG_NS, "svg");
        svg.setAttribute("viewBox", "0 0 " + width + " " + height);
        svg.setAttribute("class", "lucngan-svg-map");
        svg.setAttribute("role", mode === "detail" ? "img" : "group");
        svg.setAttribute("aria-label", "Bản đồ các điểm đến Lục Ngạn");

        var bg = document.createElementNS(SVG_NS, "rect");
        bg.setAttribute("width", String(width));
        bg.setAttribute("height", String(height));
        bg.setAttribute("fill", "#eef3ea");
        svg.appendChild(bg);

        var river = document.createElementNS(SVG_NS, "path");
        river.setAttribute("d", "M 55 315 Q 240 285 375 305 T 615 245");
        river.setAttribute("fill", "none");
        river.setAttribute("stroke", "#a8cde0");
        river.setAttribute("stroke-width", "10");
        river.setAttribute("stroke-linecap", "round");
        svg.appendChild(river);

        var road = document.createElementNS(SVG_NS, "path");
        road.setAttribute("d", "M 45 270 Q 250 265 360 278 T 625 268");
        road.setAttribute("fill", "none");
        road.setAttribute("stroke", "#d9c4a1");
        road.setAttribute("stroke-width", "4");
        road.setAttribute("stroke-dasharray", "8 6");
        svg.appendChild(road);

        var chu = project(21.3742, 106.5630);
        var chuLabel = document.createElementNS(SVG_NS, "text");
        chuLabel.setAttribute("x", String(chu.x + 12));
        chuLabel.setAttribute("y", String(chu.y + 4));
        chuLabel.setAttribute("class", "lucngan-svg-landmark");
        chuLabel.textContent = "TT. Chũ · QL31";
        svg.appendChild(chuLabel);

        var pinNodes = {};
        pins.forEach(function (pin, index) {
            var pos = project(pin.lat, pin.lng);
            var g = document.createElementNS(SVG_NS, "g");
            g.setAttribute("class", "lucngan-svg-pin" + (index === 0 ? " is-active" : ""));
            if (mode !== "detail") {
                g.setAttribute("tabindex", "0");
                g.setAttribute("role", "button");
                g.setAttribute("aria-pressed", String(index === 0));
            }
            g.setAttribute("aria-label", pin.title);

            var halo = document.createElementNS(SVG_NS, "circle");
            halo.setAttribute("cx", String(pos.x));
            halo.setAttribute("cy", String(pos.y));
            halo.setAttribute("r", mode === "detail" ? "16" : "13");
            halo.setAttribute("fill", colorFor(pin.categoryCode));
            halo.setAttribute("fill-opacity", "0.22");
            g.appendChild(halo);

            var dot = document.createElementNS(SVG_NS, "circle");
            dot.setAttribute("cx", String(pos.x));
            dot.setAttribute("cy", String(pos.y));
            dot.setAttribute("r", mode === "detail" ? "9" : "7.5");
            dot.setAttribute("fill", colorFor(pin.categoryCode));
            dot.setAttribute("stroke", "#ffffff");
            dot.setAttribute("stroke-width", "2.5");
            g.appendChild(dot);

            var label = document.createElementNS(SVG_NS, "text");
            label.setAttribute("x", String(pos.x));
            label.setAttribute("y", String(pos.y - 13));
            label.setAttribute("text-anchor", "middle");
            label.setAttribute("class", "lucngan-svg-label");
            label.textContent = pin.title;
            g.appendChild(label);

            var activate = function () {
                if (mode === "detail") {
                    return;
                }
                onSelect(pin, false);
            };
            g.addEventListener("click", activate);
            g.addEventListener("keydown", function (event) {
                if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    activate();
                }
            });

            pinNodes[pin.slug] = g;
            svg.appendChild(g);
        });

        canvas.replaceChildren(svg);

        return {
            focusSlug: function (slug) {
                Object.keys(pinNodes).forEach(function (key) {
                    pinNodes[key].classList.toggle("is-active", key === slug);
                    if (mode !== "detail") pinNodes[key].setAttribute("aria-pressed", String(key === slug));
                });
            },
            setOrigin: function () {}
        };
    }

    function initContainer(container) {
        var canvas = container.querySelector("[data-map-canvas]");
        var pins = readPins(container.getAttribute("data-pins-id"));
        if (!canvas || pins.length === 0) {
            return;
        }
        var mode = container.getAttribute("data-mode") || "overview";
        var previewEl = container.getAttribute("data-preview-id")
                ? document.getElementById(container.getAttribute("data-preview-id"))
                : null;
        var listButtons = container.querySelectorAll("[data-map-select]");
        var locateBtn = container.querySelector("[data-map-locate]");
        var chuBtn = container.querySelector("[data-map-origin-chu]");
        var statusEl = container.querySelector("[data-map-status]");

        var activeOrigin = null;
        var selectedPin = pins[0];
        var controller = { focusSlug: function () {}, setOrigin: function () {} };

        function getOrigin() {
            return activeOrigin;
        }

        function refreshChipDistances() {
            listButtons.forEach(function (btn) {
                var slug = btn.getAttribute("data-map-select");
                var match = pins.find(function (p) { return p.slug === slug; });
                if (!match) {
                    return;
                }
                var baseTitle = btn.getAttribute("data-base-title") || match.title;
                btn.setAttribute("data-base-title", baseTitle);
                if (activeOrigin) {
                    var km = haversineKm(activeOrigin.lat, activeOrigin.lng, match.lat, match.lng);
                    btn.textContent = baseTitle + " · ~" + formatDistanceKm(km);
                } else {
                    btn.textContent = baseTitle;
                }
            });
        }

        function findNearestPin(origin) {
            var nearest = null;
            var bestKm = Infinity;
            pins.forEach(function (pin) {
                var km = haversineKm(origin.lat, origin.lng, pin.lat, pin.lng);
                if (km < bestKm) {
                    bestKm = km;
                    nearest = { pin: pin, km: km };
                }
            });
            return nearest;
        }

        function applyOrigin(origin) {
            activeOrigin = origin;
            controller.setOrigin(origin);
            refreshChipDistances();
            if (selectedPin) {
                updatePreview(previewEl, selectedPin, false, activeOrigin);
            }
            if (statusEl && origin) {
                var nearest = findNearestPin(origin);
                if (nearest) {
                    statusEl.textContent = "Mốc tính: " + origin.label
                            + " · Điểm gần nhất: " + nearest.pin.title
                            + " (~" + formatDistanceKm(nearest.km) + ")";
                    statusEl.hidden = false;
                }
            }
        }

        var selectedSlug = null;
        function selectPin(pin, shouldPan) {
            selectedPin = pin;
            if (selectedSlug !== pin.slug) {
                updatePreview(previewEl, pin, selectedSlug !== null, activeOrigin);
                selectedSlug = pin.slug;
            }
            listButtons.forEach(function (btn) {
                var active = btn.getAttribute("data-map-select") === pin.slug;
                btn.classList.toggle("is-active", active);
                btn.setAttribute("aria-pressed", active ? "true" : "false");
            });
            controller.focusSlug(pin.slug, shouldPan);
        }

        container.dataset.mapReady = "true";
        if (typeof window.L !== "undefined") {
            controller = renderLeaflet(canvas, pins, mode, selectPin, getOrigin);
        } else {
            controller = renderSvgFallback(canvas, pins, mode, selectPin);
        }

        listButtons.forEach(function (btn) {
            btn.setAttribute("role", "button");
            btn.addEventListener("keydown", function (event) {
                if (event.key === " ") { event.preventDefault(); btn.click(); }
            });
            btn.addEventListener("click", function (event) {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                var slug = btn.getAttribute("data-map-select");
                var match = pins.find(function (item) { return item.slug === slug; });
                if (match) {
                    selectPin(match, true);
                }
            });
        });

        if (chuBtn) {
            chuBtn.addEventListener("click", function () {
                applyOrigin(CHU_CENTER);
                var nearest = findNearestPin(CHU_CENTER);
                if (nearest && mode !== "detail") {
                    selectPin(nearest.pin, true);
                }
            });
        }

        if (locateBtn) {
            locateBtn.addEventListener("click", function () {
                if (!navigator.geolocation) {
                    applyOrigin(CHU_CENTER);
                    if (statusEl) {
                        statusEl.textContent = "Trình duyệt không hỗ trợ GPS. Đang tính khoảng cách từ Trung tâm Chũ (QL31).";
                        statusEl.hidden = false;
                    }
                    return;
                }
                if (statusEl) {
                    statusEl.textContent = "Đang xác định tọa độ GPS của bạn...";
                    statusEl.hidden = false;
                }
                navigator.geolocation.getCurrentPosition(
                        function (pos) {
                            var userOrigin = {
                                lat: pos.coords.latitude,
                                lng: pos.coords.longitude,
                                label: "Vị trí của bạn"
                            };
                            applyOrigin(userOrigin);
                            var nearest = findNearestPin(userOrigin);
                            if (nearest && mode !== "detail") {
                                selectPin(nearest.pin, true);
                            }
                        },
                        function () {
                            applyOrigin(CHU_CENTER);
                            if (statusEl) {
                                statusEl.textContent = "Chưa cấp quyền vị trí GPS. Đã chuyển sang mốc Trung tâm Chũ (QL31).";
                                statusEl.hidden = false;
                            }
                        },
                        { enableHighAccuracy: false, timeout: 6000, maximumAge: 60000 }
                );
            });
        }

        selectPin(pins[0], false);
    }

    document.addEventListener("DOMContentLoaded", function () {
        document.querySelectorAll("[data-destination-map]").forEach(initContainer);
    });
})();
