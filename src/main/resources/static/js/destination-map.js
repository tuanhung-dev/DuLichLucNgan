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

    function nextIndexForKey(key, index, length) {
        if (key === "ArrowRight" || key === "ArrowDown") {
            return (index + 1) % length;
        }
        if (key === "ArrowLeft" || key === "ArrowUp") {
            return (index - 1 + length) % length;
        }
        if (key === "Home") {
            return 0;
        }
        if (key === "End") {
            return length - 1;
        }
        return -1;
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
            img.alt = pin.imageAlt || pin.title;
            img.width = 640;
            img.height = 420;
            img.loading = "lazy";
            img.addEventListener("error", function () {
                img.hidden = true;
            });
            media.appendChild(img);
            if (pin.illustrative) {
                media.appendChild(el("span", "destination-image-credit", "Ảnh minh họa"));
            }
            previewEl.appendChild(media);
        }
        var copy = el("div", "destination-map-preview-copy");
        var cat = el("span", "destination-map-preview-cat", pin.categoryLabel);
        cat.setAttribute("data-category", pin.categoryCode || "");
        cat.style.setProperty("--pin-color", colorFor(pin.categoryCode));
        copy.appendChild(cat);
        copy.appendChild(el("h3", null, pin.title));
        copy.appendChild(el("p", "destination-map-preview-area", pin.area));
        if (pin.bestSeason) {
            copy.appendChild(el("p", "destination-map-preview-season", "Thời điểm ghé: " + pin.bestSeason));
        }
        if (pin.idealHours) {
            copy.appendChild(el("p", "destination-map-preview-hours", "Khung giờ gợi ý: " + pin.idealHours));
        }
        if (origin && isFinite(origin.lat) && isFinite(origin.lng)) {
            var distKm = haversineKm(origin.lat, origin.lng, pin.lat, pin.lng);
            copy.appendChild(el("p", "destination-map-preview-distance",
                    "Khoảng cách từ " + origin.label + ": ~" + formatDistanceKm(distKm) + " (đường chim bay)"));
        } else if (pin.distanceFromCenter) {
            copy.appendChild(el("p", "destination-map-preview-distance", "Khoảng cách: " + pin.distanceFromCenter));
        }
        copy.appendChild(el("p", "destination-map-preview-summary", pin.summary));
        copy.appendChild(el("p", "destination-map-preview-coords",
                pin.lat.toFixed(4) + "° B, " + pin.lng.toFixed(4) + "° Đ"));

        var actions = el("div", "destination-map-preview-actions");
        var cta = el("a", "site-button site-button-primary", "Xem hồ sơ chi tiết →");
        cta.href = pin.url;
        actions.appendChild(cta);

        if (origin && isFinite(origin.lat) && isFinite(origin.lng)) {
            var routeLink = el("a", "text-link destination-map-dir-link",
                    "Chỉ đường từ " + origin.label + " ↗");
            routeLink.href = buildDirectionsUrl(origin, pin);
            routeLink.target = "_blank";
            routeLink.rel = "noopener noreferrer";
            actions.appendChild(routeLink);
            if (pin.mapUrl) {
                var gmapLink = el("a", "text-link destination-map-source-link", "Google Maps ↗");
                gmapLink.href = pin.mapUrl;
                gmapLink.target = "_blank";
                gmapLink.rel = "noopener noreferrer";
                actions.appendChild(gmapLink);
            }
        } else {
            var dirLink = el("a", "text-link destination-map-dir-link",
                    pin.mapUrl ? "Chỉ đường Google Maps ↗" : "Chỉ đường trên OpenStreetMap ↗");
            dirLink.href = pin.mapUrl || buildDirectionsUrl(CHU_CENTER, pin);
            dirLink.target = "_blank";
            dirLink.rel = "noopener noreferrer";
            actions.appendChild(dirLink);
        }

        if (pin.sourceUrl) {
            var sourceLink = el("a", "text-link destination-map-source-link", "Nguồn tham khảo ↗");
            sourceLink.href = pin.sourceUrl;
            sourceLink.target = "_blank";
            sourceLink.rel = "noopener noreferrer";
            actions.appendChild(sourceLink);
        }

        copy.appendChild(actions);
        previewEl.appendChild(copy);

        previewEl.classList.remove("is-updating");
        if (animate && !reducedMotion.matches) {
            void previewEl.offsetWidth;
            previewEl.classList.add("is-updating");
        }
    }

    function renderLeaflet(canvas, pins, mode, onSelect, getOrigin, onTileFallback) {
        var map = window.L.map(canvas, {
            scrollWheelZoom: false,
            zoomAnimation: !reducedMotion.matches,
            fadeAnimation: !reducedMotion.matches,
            markerZoomAnimation: !reducedMotion.matches
        });
        var tileLayer = window.L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 18,
            attribution: "&copy; OpenStreetMap"
        }).addTo(map);

        var loadedTiles = 0;
        var failedTiles = 0;
        var fellBack = false;

        tileLayer.on("tileload", function () {
            loadedTiles += 1;
        });
        tileLayer.on("tileerror", function () {
            failedTiles += 1;
            var offlineNow = typeof navigator !== "undefined" && navigator.onLine === false;
            if (!fellBack && loadedTiles === 0 && (offlineNow || failedTiles >= 3)) {
                fellBack = true;
                try {
                    map.remove();
                } catch (err) {
                    canvas.replaceChildren();
                }
                if (typeof onTileFallback === "function") {
                    onTileFallback();
                }
            }
        });

        var markers = {};
        var orderedEntries = [];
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

        pins.forEach(function (pin, index) {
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
                onSelect(pin, { pan: false, openPopup: true });
            });

            var entry = { marker: marker, pin: pin, index: index };
            markers[pin.slug] = entry;
            orderedEntries.push(entry);
            bounds.push([pin.lat, pin.lng]);

            var markerEl = marker.getElement();
            if (markerEl && mode !== "detail") {
                markerEl.setAttribute("tabindex", "0");
                markerEl.setAttribute("role", "button");
                markerEl.setAttribute("aria-label", "Chọn điểm trên bản đồ: " + pin.title + " (" + pin.categoryLabel + ")");
                markerEl.setAttribute("aria-pressed", "false");
                markerEl.addEventListener("keydown", function (event) {
                    if (event.key === "Enter" || event.key === " ") {
                        event.preventDefault();
                        onSelect(pin, { pan: true, openPopup: true });
                        return;
                    }
                    var targetIdx = nextIndexForKey(event.key, index, orderedEntries.length);
                    if (targetIdx >= 0) {
                        event.preventDefault();
                        var targetEntry = orderedEntries[targetIdx];
                        onSelect(targetEntry.pin, { pan: true, openPopup: true });
                        var nextEl = targetEntry.marker.getElement();
                        if (nextEl && typeof nextEl.focus === "function") {
                            nextEl.focus();
                        }
                    }
                });
            }
        });

        if (pins.length === 1 || mode === "detail") {
            map.setView([pins[0].lat, pins[0].lng], 13);
        } else if (bounds.length > 1) {
            map.fitBounds(bounds, { padding: [36, 36], maxZoom: 13 });
        }

        return {
            focusSlug: function (slug, shouldPan, openPopup) {
                orderedEntries.forEach(function (item) {
                    var node = item.marker.getElement();
                    if (node && mode !== "detail") {
                        node.setAttribute("aria-pressed", item.pin.slug === slug ? "true" : "false");
                    }
                });
                var entry = markers[slug];
                if (entry) {
                    highlightPin(entry.pin);
                    if (shouldPan) {
                        map.stop();
                        map.panTo(entry.marker.getLatLng(), { animate: !reducedMotion.matches });
                        if (openPopup !== false) {
                            entry.marker.openPopup();
                        }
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

    function renderSvgFallback(canvas, pins, mode, onSelect, initialOrigin) {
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
        svg.setAttribute("aria-label", "Sơ đồ các điểm đến Lục Ngạn");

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

        var originGroup = document.createElementNS(SVG_NS, "g");
        originGroup.setAttribute("class", "lucngan-svg-origin");
        svg.appendChild(originGroup);

        function drawOrigin(origin) {
            originGroup.replaceChildren();
            if (!origin || !isFinite(origin.lat) || !isFinite(origin.lng)) {
                return;
            }
            var pos = project(origin.lat, origin.lng);
            var dot = document.createElementNS(SVG_NS, "circle");
            dot.setAttribute("cx", String(pos.x));
            dot.setAttribute("cy", String(pos.y));
            dot.setAttribute("r", "7");
            dot.setAttribute("fill", "#f59e0b");
            dot.setAttribute("stroke", "#111827");
            dot.setAttribute("stroke-width", "2.5");
            originGroup.appendChild(dot);
        }

        drawOrigin(initialOrigin);

        var pinNodes = {};
        var orderedNodes = [];
        pins.forEach(function (pin, index) {
            var pos = project(pin.lat, pin.lng);
            var g = document.createElementNS(SVG_NS, "g");
            g.setAttribute("class", "lucngan-svg-pin" + (index === 0 ? " is-active" : ""));
            if (mode !== "detail") {
                g.setAttribute("tabindex", "0");
                g.setAttribute("role", "button");
                g.setAttribute("aria-pressed", String(index === 0));
            }
            g.setAttribute("aria-label", "Chọn điểm trên sơ đồ: " + pin.title + " (" + pin.categoryLabel + ")");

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
                onSelect(pin, { pan: false, openPopup: false });
            };
            g.addEventListener("click", activate);
            g.addEventListener("keydown", function (event) {
                if (mode === "detail") {
                    return;
                }
                if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    activate();
                    return;
                }
                var targetIdx = nextIndexForKey(event.key, index, orderedNodes.length);
                if (targetIdx >= 0) {
                    event.preventDefault();
                    var nextEntry = orderedNodes[targetIdx];
                    onSelect(nextEntry.pin, { pan: false, openPopup: false });
                    if (typeof nextEntry.node.focus === "function") {
                        nextEntry.node.focus();
                    }
                }
            });

            pinNodes[pin.slug] = g;
            orderedNodes.push({ pin: pin, node: g });
            svg.appendChild(g);
        });

        canvas.replaceChildren(svg);

        return {
            focusSlug: function (slug) {
                Object.keys(pinNodes).forEach(function (key) {
                    pinNodes[key].classList.toggle("is-active", key === slug);
                    if (mode !== "detail") {
                        pinNodes[key].setAttribute("aria-pressed", String(key === slug));
                    }
                });
            },
            setOrigin: drawOrigin
        };
    }

    function initContainer(container) {
        var canvas = container.querySelector("[data-map-canvas]");
        var pins = readPins(container.getAttribute("data-pins-id"));
        if (!canvas || pins.length === 0) {
            return;
        }
        var mode = container.getAttribute("data-mode") || "overview";
        var previewId = container.getAttribute("data-preview-id");
        var previewEl = previewId ? document.getElementById(previewId) : null;
        var scope = container.closest("[data-map-cards-scope]") || container.parentElement;
        var listButtons = Array.prototype.slice.call(container.querySelectorAll("[data-map-select]"));
        var cardNodes = scope ? Array.prototype.slice.call(scope.querySelectorAll("[data-destination-slug]")) : [];
        var cardButtons = scope ? Array.prototype.slice.call(scope.querySelectorAll("[data-map-card-select]")) : [];
        var locateBtn = container.querySelector("[data-map-locate]");
        var chuBtn = container.querySelector("[data-map-origin-chu]");
        var statusEl = container.querySelector("[data-map-status]");

        var activeOrigin = null;
        var selectedPin = pins[0];
        var selectedSlug = null;
        var controller = { focusSlug: function () {}, setOrigin: function () {} };

        function getOrigin() {
            return activeOrigin;
        }

        function showStatus(message) {
            if (!statusEl || !message) {
                return;
            }
            statusEl.textContent = message;
            statusEl.hidden = false;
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
            if (origin) {
                var nearest = findNearestPin(origin);
                if (nearest) {
                    showStatus("Mốc tính: " + origin.label
                            + " · Điểm gần nhất: " + nearest.pin.title
                            + " (~" + formatDistanceKm(nearest.km) + ")");
                }
            }
        }

        function syncCards(slug) {
            cardNodes.forEach(function (card) {
                var active = card.getAttribute("data-destination-slug") === slug;
                card.classList.toggle("is-selected", active);
                card.setAttribute("data-map-selected", active ? "true" : "false");
            });
            cardButtons.forEach(function (btn) {
                var active = btn.getAttribute("data-map-card-select") === slug;
                btn.classList.toggle("is-active", active);
                btn.setAttribute("aria-pressed", active ? "true" : "false");
                var labelNode = btn.querySelector("[data-map-card-label]");
                if (labelNode) {
                    labelNode.textContent = active ? "Đang chọn trên bản đồ" : "Xem trên bản đồ";
                }
            });
        }

        function selectPin(pin, options) {
            var opts = typeof options === "boolean"
                    ? { pan: options, openPopup: options }
                    : (options || {});
            selectedPin = pin;
            if (selectedSlug !== pin.slug) {
                updatePreview(previewEl, pin, selectedSlug !== null, activeOrigin);
                selectedSlug = pin.slug;
            }
            listButtons.forEach(function (btn) {
                var active = btn.getAttribute("data-map-select") === pin.slug;
                btn.classList.toggle("is-active", active);
                btn.setAttribute("aria-pressed", active ? "true" : "false");
                if (active && opts.scrollChip && typeof btn.scrollIntoView === "function") {
                    btn.scrollIntoView({
                        behavior: reducedMotion.matches ? "auto" : "smooth",
                        inline: "nearest",
                        block: "nearest"
                    });
                }
            });
            syncCards(pin.slug);
            controller.focusSlug(pin.slug, Boolean(opts.pan), opts.openPopup);

            if (opts.scrollToPreview) {
                var scrollTarget = window.matchMedia("(max-width: 54rem)").matches && previewEl
                        ? previewEl
                        : container;
                if (scrollTarget && typeof scrollTarget.scrollIntoView === "function") {
                    scrollTarget.scrollIntoView({
                        behavior: reducedMotion.matches ? "auto" : "smooth",
                        block: "nearest"
                    });
                }
            }
        }

        function activateSvgFallback(message) {
            container.dataset.mapFallback = "svg";
            controller = renderSvgFallback(canvas, pins, mode, selectPin, activeOrigin);
            if (selectedPin) {
                controller.focusSlug(selectedPin.slug, false);
            }
            if (mode !== "detail" && message) {
                showStatus(message);
            }
        }

        container.dataset.mapReady = "true";
        if (scope) {
            scope.dataset.mapReady = "true";
        }

        if (typeof window.L !== "undefined") {
            controller = renderLeaflet(canvas, pins, mode, selectPin, getOrigin, function () {
                activateSvgFallback("Nền bản đồ trực tuyến tạm không tải được — đã chuyển sang sơ đồ Lục Ngạn cục bộ. Bạn vẫn có thể chọn ghim hoặc mở hồ sơ từ danh sách bên dưới.");
            });
        } else {
            activateSvgFallback("Đang dùng sơ đồ Lục Ngạn cục bộ do nền bản đồ trực tuyến chưa tải được. Bạn vẫn có thể chọn ghim hoặc mở hồ sơ từ danh sách bên dưới.");
        }

        listButtons.forEach(function (btn, index) {
            btn.setAttribute("role", "button");
            if (previewId) {
                btn.setAttribute("aria-controls", previewId);
            }
            btn.addEventListener("keydown", function (event) {
                if (event.key === " ") {
                    event.preventDefault();
                    btn.click();
                    return;
                }
                var targetIdx = nextIndexForKey(event.key, index, listButtons.length);
                if (targetIdx >= 0) {
                    event.preventDefault();
                    var targetBtn = listButtons[targetIdx];
                    targetBtn.focus();
                    var slug = targetBtn.getAttribute("data-map-select");
                    var match = pins.find(function (item) { return item.slug === slug; });
                    if (match) {
                        selectPin(match, { pan: true, openPopup: true, scrollChip: true });
                    }
                }
            });
            btn.addEventListener("click", function (event) {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) {
                    return;
                }
                event.preventDefault();
                var slug = btn.getAttribute("data-map-select");
                var match = pins.find(function (item) { return item.slug === slug; });
                if (match) {
                    selectPin(match, { pan: true, openPopup: true, scrollChip: true });
                }
            });
        });

        cardButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                var slug = btn.getAttribute("data-map-card-select");
                var match = pins.find(function (item) { return item.slug === slug; });
                if (match) {
                    selectPin(match, { pan: true, openPopup: true, scrollChip: true, scrollToPreview: true });
                }
            });
        });

        if (chuBtn) {
            chuBtn.addEventListener("click", function () {
                applyOrigin(CHU_CENTER);
                var nearest = findNearestPin(CHU_CENTER);
                if (nearest && mode !== "detail") {
                    selectPin(nearest.pin, { pan: true, openPopup: true, scrollChip: true });
                }
            });
        }

        if (locateBtn) {
            locateBtn.addEventListener("click", function () {
                if (!navigator.geolocation) {
                    applyOrigin(CHU_CENTER);
                    showStatus("Trình duyệt không hỗ trợ GPS. Đang tính khoảng cách từ Trung tâm Chũ (QL31).");
                    return;
                }
                showStatus("Đang xác định tọa độ GPS của bạn...");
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
                                selectPin(nearest.pin, { pan: true, openPopup: true, scrollChip: true });
                            }
                        },
                        function () {
                            applyOrigin(CHU_CENTER);
                            showStatus("Chưa cấp quyền vị trí GPS. Đã chuyển sang mốc Trung tâm Chũ (QL31).");
                        },
                        { enableHighAccuracy: false, timeout: 6000, maximumAge: 60000 }
                );
            });
        }

        selectPin(pins[0], { pan: false, openPopup: false });
    }

    document.addEventListener("DOMContentLoaded", function () {
        document.querySelectorAll("[data-destination-map]").forEach(initContainer);
    });
})();
