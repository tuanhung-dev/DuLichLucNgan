(() => {
    const header = document.querySelector('[data-site-header]');
    const preference = window.matchMedia('(prefers-reduced-motion: reduce)');
    const precisionPointer = window.matchMedia('(hover: hover) and (pointer: fine)');
    const clamp = (value, min, max) => Math.max(min, Math.min(max, value));

    // Animate a story image once it actually enters view. Its resting state is always readable.
    const pictures = document.querySelectorAll('[data-story-image]');
    if (pictures.length && 'IntersectionObserver' in window) {
        const observer = new IntersectionObserver(entries => {
            for (const entry of entries) {
                if (!entry.isIntersecting) continue;
                entry.target.classList.add('in-view');
                observer.unobserve(entry.target);
            }
        }, { threshold: .1 });
        pictures.forEach(picture => observer.observe(picture));
    }

    // -------------------------------------------------------------------------
    // Phase 1.1: Spring Top Dock Navigation (adapted from ThreeUI topDockController.ts)
    // -------------------------------------------------------------------------
    function initTopDock(root) {
        if (!root) return;
        const rawItems = Array.from(root.querySelectorAll('[data-dock-item], a'));
        if (!rawItems.length) return;

        const options = {
            proximity: 132,
            spring: 0.19,
            damping: 0.70,
            widthGrowth: 14,
            heightGrowth: 7,
            drop: 2.5
        };

        const items = rawItems.map(element => {
            if (!element.hasAttribute('data-dock-item')) {
                element.setAttribute('data-dock-item', '');
            }
            return {
                element,
                baseWidth: 0,
                baseHeight: 0,
                value: 0,
                velocity: 0,
                target: 0
            };
        });

        let enabled = false;
        let pointerActive = false;
        let dirty = false;
        let rafId = 0;

        const canAnimate = () =>
            !preference.matches &&
            precisionPointer.matches &&
            window.innerWidth > 928 &&
            root.clientWidth > 0;

        const applyLayout = () => {
            for (const state of items) {
                const value = clamp(state.value, 0, 1.08);
                if (!enabled || (value === 0 && state.target === 0)) {
                    state.element.style.width = '';
                    state.element.style.height = '';
                    state.element.style.transform = '';
                    state.element.style.removeProperty('--dock-influence');
                    continue;
                }
                const extraWidth = Math.min(options.widthGrowth, state.baseWidth * 0.22);
                const extraHeight = options.heightGrowth;
                state.element.style.width = `${(state.baseWidth + extraWidth * value).toFixed(2)}px`;
                state.element.style.height = `${(state.baseHeight + extraHeight * value).toFixed(2)}px`;
                state.element.style.transform = `translateY(${(value * options.drop).toFixed(2)}px)`;
                state.element.style.setProperty('--dock-influence', value.toFixed(3));
            }
        };

        const scheduleDraw = () => {
            if (!rafId && enabled && dirty) {
                rafId = window.requestAnimationFrame(draw);
            }
        };

        const measure = () => {
            enabled = canAnimate();
            for (const state of items) {
                state.element.style.width = '';
                state.element.style.height = '';
                state.element.style.transform = '';
                state.element.style.removeProperty('--dock-influence');
                state.element.dataset.dockNear = 'false';
            }
            for (const state of items) {
                const rect = state.element.getBoundingClientRect();
                state.baseWidth = rect.width;
                state.baseHeight = rect.height;
                state.value = 0;
                state.velocity = 0;
                state.target = 0;
            }
            pointerActive = false;
            dirty = false;
            root.dataset.dockState = enabled ? 'idle' : 'static';
        };

        const setTargets = clientX => {
            if (!enabled) return;
            const rects = items.map(state => state.element.getBoundingClientRect());
            for (let index = 0; index < items.length; index += 1) {
                const rect = rects[index];
                const center = rect.left + rect.width * 0.5;
                const proximity = clamp(1 - Math.abs(clientX - center) / Math.max(1, options.proximity), 0, 1);
                const influence = proximity * proximity * (3 - 2 * proximity);
                items[index].target = influence;
                items[index].element.dataset.dockNear = influence > 0.08 ? 'true' : 'false';
            }
            pointerActive = true;
            dirty = true;
            root.dataset.dockState = 'active';
            scheduleDraw();
        };

        const focusItem = item => {
            if (!enabled) return;
            const index = items.findIndex(state => state.element === item);
            if (index < 0) return;
            items.forEach((state, itemIndex) => {
                state.target = itemIndex === index ? 1 : Math.abs(itemIndex - index) === 1 ? 0.24 : 0;
                state.element.dataset.dockNear = state.target > 0.08 ? 'true' : 'false';
            });
            pointerActive = false;
            dirty = true;
            root.dataset.dockState = 'focus';
            scheduleDraw();
        };

        const reset = () => {
            pointerActive = false;
            dirty = true;
            items.forEach(state => {
                state.target = 0;
                state.element.dataset.dockNear = 'false';
            });
            scheduleDraw();
        };

        function draw() {
            rafId = 0;
            if (!enabled || !dirty) return;
            let moving = false;
            for (const state of items) {
                state.velocity += (state.target - state.value) * options.spring;
                state.velocity *= options.damping;
                state.value += state.velocity;
                if (Math.abs(state.target - state.value) < 0.001 && Math.abs(state.velocity) < 0.001) {
                    state.value = state.target;
                    state.velocity = 0;
                } else {
                    moving = true;
                }
            }
            applyLayout();
            if (moving) {
                rafId = window.requestAnimationFrame(draw);
            } else {
                dirty = false;
                if (items.every(state => state.target === 0)) {
                    root.dataset.dockState = 'idle';
                }
            }
        }

        root.addEventListener('pointermove', event => setTargets(event.clientX));
        root.addEventListener('pointerleave', reset);
        root.addEventListener('focusin', event => {
            const item = event.target.closest('[data-dock-item]');
            if (item) focusItem(item);
        });
        root.addEventListener('focusout', () => {
            window.requestAnimationFrame(() => {
                if (!root.contains(document.activeElement)) reset();
            });
        });
        root.addEventListener('click', reset);
        window.addEventListener('pointermove', event => {
            if (!pointerActive) return;
            const rootRect = root.getBoundingClientRect();
            const pad = 16;
            const outside =
                event.clientX < rootRect.left - pad ||
                event.clientX > rootRect.right + pad ||
                event.clientY < rootRect.top - pad ||
                event.clientY > rootRect.bottom + pad;
            if (outside) reset();
        }, { passive: true });

        if (document.fonts && document.fonts.ready) {
            document.fonts.ready.then(measure);
        }
        window.addEventListener('resize', measure);
        preference.addEventListener('change', measure);
        precisionPointer.addEventListener('change', measure);
        measure();
    }

    if (header) {
        initTopDock(header.querySelector('.site-nav'));
    }

    // -------------------------------------------------------------------------
    // Phase 1.2: Tactile CTA Buttons (clean radial sheen & tactile press, no text sliding)
    // -------------------------------------------------------------------------
    function initSlidingTactileButtons() {
        if (preference.matches) return;
        const buttons = document.querySelectorAll('.site-button');
        buttons.forEach(button => {
            if (button.dataset.ctaEnhanced === 'true') return;
            if (!button.textContent || !button.textContent.trim()) return;

            const sheen = document.createElement('span');
            sheen.className = 'site-button__sheen';
            sheen.setAttribute('aria-hidden', 'true');

            const glow = document.createElement('span');
            glow.className = 'site-button__glow';
            glow.setAttribute('aria-hidden', 'true');

            button.append(sheen, glow);
            button.dataset.ctaEnhanced = 'true';

            button.addEventListener('pointermove', event => {
                const rect = button.getBoundingClientRect();
                if (!rect.width || !rect.height) return;
                const x = ((event.clientX - rect.left) / rect.width) * 100;
                const y = ((event.clientY - rect.top) / rect.height) * 100;
                button.style.setProperty('--btn-x', `${x.toFixed(1)}%`);
                button.style.setProperty('--btn-y', `${y.toFixed(1)}%`);
            }, { passive: true });
        });
    }

    initSlidingTactileButtons();

    // -------------------------------------------------------------------------
    // Phase 1.4: Laptop Tactile 3D Cards
    // -------------------------------------------------------------------------
    function initInteractiveCards() {
        if (preference.matches || !precisionPointer.matches) return;
        const cards = document.querySelectorAll(
            '.editorial-card, .landing-topic-card, .destination-card, .catalog-item, .season-phase-card'
        );
        cards.forEach(card => {
            card.dataset.tactileCard = 'true';
            card.addEventListener('pointermove', event => {
                if (preference.matches || !precisionPointer.matches || window.innerWidth <= 928) return;
                const rect = card.getBoundingClientRect();
                if (!rect.width || !rect.height) return;
                const nx = (event.clientX - rect.left) / rect.width - 0.5;
                const ny = (event.clientY - rect.top) / rect.height - 0.5;
                const rx = clamp(-ny * 4.2, -2.4, 2.4);
                const ry = clamp(nx * 4.2, -2.4, 2.4);
                card.style.setProperty('--card-rx', `${rx.toFixed(2)}deg`);
                card.style.setProperty('--card-ry', `${ry.toFixed(2)}deg`);
                card.dataset.cardActive = 'true';
            }, { passive: true });

            const resetCard = () => {
                card.dataset.cardActive = 'false';
                card.style.removeProperty('--card-rx');
                card.style.removeProperty('--card-ry');
            };
            card.addEventListener('pointerleave', resetCard);
            card.addEventListener('blur', resetCard, true);
        });
    }

    initInteractiveCards();

    // -------------------------------------------------------------------------
    // Phase 4.1: ThinkingButton Submit Microinteraction (from ThreeUI ThinkingButton)
    // -------------------------------------------------------------------------
    function initThinkingButtons() {
        if (preference.matches) return;
        const submitButtons = document.querySelectorAll('form button.site-button[type="submit"]');
        submitButtons.forEach(button => {
            button.dataset.thinkingButton = 'true';
            const form = button.closest('form');
            if (!form) return;
            form.addEventListener('focusin', () => {
                button.dataset.thinkingActive = 'true';
            });
            form.addEventListener('focusout', () => {
                window.requestAnimationFrame(() => {
                    if (!form.contains(document.activeElement)) {
                        delete button.dataset.thinkingActive;
                    }
                });
            });
            form.addEventListener('submit', () => {
                button.dataset.thinkingActive = 'true';
            });
        });
    }

    // -------------------------------------------------------------------------
    // Phase 4.2: Kinetic Lathe Engraved Certificate & Seal (from ThreeUI EngravedCertificate)
    // -------------------------------------------------------------------------
    function initEngravedCertificates() {
        const targets = document.querySelectorAll('.booking-receipt, .booking-guide');
        if (!targets.length) return;
        const TAU = Math.PI * 2;
        const ink = alpha => `rgba(31, 58, 48, ${alpha})`;

        function drawPlate(canvas, w, h) {
            const ctx = canvas.getContext('2d');
            if (!ctx) return;
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = Math.max(2, Math.round(w * dpr));
            canvas.height = Math.max(2, Math.round(h * dpr));
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            ctx.clearRect(0, 0, w, h);

            // Subtle guilloche wave field
            ctx.lineWidth = 0.5;
            ctx.strokeStyle = ink(0.055);
            const pitch = 7.5;
            const rows = Math.ceil(h / pitch) + 2;
            ctx.beginPath();
            for (let i = 0; i < rows; i += 1) {
                const y0 = i * pitch - 3;
                const ph = i * 0.44;
                for (let x = 0; x <= w; x += 8) {
                    const y = y0 + 2.6 * Math.sin(x * 0.014 + ph) + 1.4 * Math.sin(x * 0.033 - ph * 1.7);
                    if (x === 0) ctx.moveTo(x, y);
                    else ctx.lineTo(x, y);
                }
            }
            ctx.stroke();

            // Double engraved border frame
            const pad = 10;
            ctx.strokeStyle = ink(0.18);
            ctx.lineWidth = 0.9;
            ctx.strokeRect(pad, pad, Math.max(1, w - pad * 2), Math.max(1, h - pad * 2));
            ctx.strokeStyle = ink(0.10);
            ctx.lineWidth = 0.6;
            ctx.strokeRect(pad + 4, pad + 4, Math.max(1, w - (pad + 4) * 2), Math.max(1, h - (pad + 4) * 2));
        }

        function drawRosette(canvas, phase) {
            const ctx = canvas.getContext('2d');
            if (!ctx) return;
            const size = 88;
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            if (canvas.width !== Math.round(size * dpr)) {
                canvas.width = Math.round(size * dpr);
                canvas.height = Math.round(size * dpr);
            }
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            ctx.clearRect(0, 0, size, size);

            const cx = size * 0.5;
            const cy = size * 0.5;
            const n = 10;
            const pts = 160;
            const m = 11;
            const d = 5.5;
            const A = 28;

            ctx.lineWidth = 0.55;
            ctx.strokeStyle = ink(0.24);
            ctx.beginPath();
            for (let k = 0; k < n; k += 1) {
                const f = k / n;
                const phi = phase + f * TAU;
                const a = A * (1 - 0.08 * f);
                for (let i = 0; i <= pts; i += 1) {
                    const t = (i / pts) * TAU;
                    const x = cx + a * Math.cos(t) + d * Math.cos(m * t + phi);
                    const y = cy + a * Math.sin(t) - d * Math.sin(m * t + phi);
                    if (i === 0) ctx.moveTo(x, y);
                    else ctx.lineTo(x, y);
                }
            }
            ctx.stroke();
        }

        targets.forEach(card => {
            const plateCanvas = document.createElement('canvas');
            plateCanvas.className = 'engraved-plate-canvas';
            plateCanvas.setAttribute('aria-hidden', 'true');

            const rosetteCanvas = document.createElement('canvas');
            rosetteCanvas.className = 'engraved-rosette-seal';
            rosetteCanvas.setAttribute('aria-hidden', 'true');

            card.prepend(plateCanvas, rosetteCanvas);

            const updatePlate = () => {
                const rect = card.getBoundingClientRect();
                if (rect.width && rect.height) {
                    drawPlate(plateCanvas, rect.width, rect.height);
                }
            };
            updatePlate();
            if ('ResizeObserver' in window) {
                new ResizeObserver(updatePlate).observe(card);
            } else {
                window.addEventListener('resize', updatePlate);
            }

            let phase = 0;
            let visible = true;
            let rafId = 0;
            const tickRosette = () => {
                rafId = 0;
                if (preference.matches || !visible || document.hidden) return;
                phase += 0.008;
                drawRosette(rosetteCanvas, phase);
                rafId = window.requestAnimationFrame(tickRosette);
            };
            drawRosette(rosetteCanvas, 0);
            if (!preference.matches) {
                if ('IntersectionObserver' in window) {
                    new IntersectionObserver(entries => {
                        if (!entries[0]) return;
                        visible = entries[0].isIntersecting;
                        if (visible && !rafId) rafId = window.requestAnimationFrame(tickRosette);
                    }, { threshold: 0.05 }).observe(card);
                }
                rafId = window.requestAnimationFrame(tickRosette);
            }
        });
    }

    initThinkingButtons();
    initEngravedCertificates();

    // -------------------------------------------------------------------------
    // Phase 5.1: Season Daylight Hill & Orchard Landscape (from ThreeUI LandscapeScene)
    // -------------------------------------------------------------------------
    function initSeasonDaylightLandscape() {
        const cover = document.querySelector('.season-cover');
        if (!cover) return;

        const canvas = document.createElement('canvas');
        canvas.className = 'scenic-backdrop-canvas';
        canvas.setAttribute('aria-hidden', 'true');
        cover.prepend(canvas);
        const ctx = canvas.getContext('2d');
        if (!ctx) return;

        const PALETTES = {
            sunrise: {
                skyTop: 'rgba(252, 232, 214, 0.65)',
                skyBottom: 'rgba(249, 243, 229, 0.25)',
                sunColor: 'rgba(238, 122, 72, 0.34)',
                sunX: 0.24,
                sunY: 0.34,
                ridgeFar: 'rgba(176, 134, 118, 0.16)',
                ridgeMid: 'rgba(94, 128, 102, 0.18)',
                ridgeNear: 'rgba(35, 68, 51, 0.15)',
                mote: 'rgba(234, 88, 12, 0.45)'
            },
            noon: {
                skyTop: 'rgba(224, 242, 233, 0.62)',
                skyBottom: 'rgba(251, 248, 241, 0.22)',
                sunColor: 'rgba(250, 204, 21, 0.28)',
                sunX: 0.52,
                sunY: 0.20,
                ridgeFar: 'rgba(116, 158, 136, 0.16)',
                ridgeMid: 'rgba(64, 114, 86, 0.18)',
                ridgeNear: 'rgba(35, 68, 51, 0.14)',
                mote: 'rgba(164, 43, 54, 0.38)'
            },
            sunset: {
                skyTop: 'rgba(245, 212, 190, 0.68)',
                skyBottom: 'rgba(248, 237, 222, 0.28)',
                sunColor: 'rgba(194, 65, 12, 0.36)',
                sunX: 0.78,
                sunY: 0.40,
                ridgeFar: 'rgba(164, 92, 82, 0.18)',
                ridgeMid: 'rgba(110, 84, 68, 0.19)',
                ridgeNear: 'rgba(54, 44, 38, 0.16)',
                mote: 'rgba(217, 119, 6, 0.48)'
            }
        };

        let mode = 'sunrise';
        let w = 1, h = 1, t = 0, visible = true, rafId = 0;
        let pointerX = 0.5, pointerY = 0.5;
        const motes = Array.from({ length: 28 }, (_, i) => ({
            u: (i * 0.37) % 1,
            v: (i * 0.61) % 1,
            r: 2 + (i % 4) * 1.1,
            sp: 0.4 + (i % 5) * 0.15
        }));

        const resize = () => {
            const rect = cover.getBoundingClientRect();
            w = Math.max(1, Math.round(rect.width));
            h = Math.max(1, Math.round(rect.height));
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = Math.round(w * dpr);
            canvas.height = Math.round(h * dpr);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        };

        const drawRidge = (yBase, amp, freq, phase, fill) => {
            ctx.fillStyle = fill;
            ctx.beginPath();
            ctx.moveTo(0, h);
            for (let x = 0; x <= w; x += 10) {
                const nx = x / Math.max(1, w);
                const y = yBase +
                    Math.sin(nx * freq + phase) * amp +
                    Math.cos(nx * freq * 1.7 - phase * 0.6) * (amp * 0.45);
                ctx.lineTo(x, y);
            }
            ctx.lineTo(w, h);
            ctx.closePath();
            ctx.fill();
        };

        const render = () => {
            rafId = 0;
            const pal = PALETTES[mode] || PALETTES.sunrise;
            ctx.clearRect(0, 0, w, h);

            const sky = ctx.createLinearGradient(0, 0, 0, h);
            sky.addColorStop(0, pal.skyTop);
            sky.addColorStop(1, pal.skyBottom);
            ctx.fillStyle = sky;
            ctx.fillRect(0, 0, w, h);

            const sx = w * pal.sunX + (pointerX - 0.5) * 28;
            const sy = h * pal.sunY + (pointerY - 0.5) * 16;
            const sunR = Math.min(w, h) * 0.34;
            const sun = ctx.createRadialGradient(sx, sy, 2, sx, sy, sunR);
            sun.addColorStop(0, pal.sunColor);
            sun.addColorStop(1, 'rgba(255, 255, 255, 0)');
            ctx.fillStyle = sun;
            ctx.beginPath();
            ctx.arc(sx, sy, sunR, 0, Math.PI * 2);
            ctx.fill();

            drawRidge(h * 0.58, 22, 4.2, t * 0.18 + pointerX * 0.5, pal.ridgeFar);
            drawRidge(h * 0.70, 28, 3.4, -t * 0.14 + pointerX * 0.8, pal.ridgeMid);
            drawRidge(h * 0.82, 20, 5.1, t * 0.22 + pointerX * 1.1, pal.ridgeNear);

            ctx.fillStyle = pal.mote;
            for (const m of motes) {
                const mx = ((m.u + t * 0.015 * m.sp) % 1) * w;
                const my = ((m.v - t * 0.012 * m.sp + 1) % 1) * h;
                ctx.beginPath();
                ctx.arc(mx, my, m.r, 0, Math.PI * 2);
                ctx.fill();
            }

            if (!preference.matches && visible && !document.hidden) {
                t += 0.016;
                rafId = window.requestAnimationFrame(render);
            }
        };

        cover.addEventListener('pointermove', e => {
            const r = cover.getBoundingClientRect();
            if (!r.width || !r.height) return;
            pointerX = (e.clientX - r.left) / r.width;
            pointerY = (e.clientY - r.top) / r.height;
        }, { passive: true });

        cover.querySelectorAll('[data-daylight-mode]').forEach(btn => {
            btn.addEventListener('click', () => {
                mode = btn.dataset.daylightMode || 'sunrise';
                cover.querySelectorAll('[data-daylight-mode]').forEach(b => b.classList.toggle('is-active', b === btn));
                if (!rafId) render();
            });
        });

        if ('ResizeObserver' in window) new ResizeObserver(() => { resize(); if (!rafId) render(); }).observe(cover);
        if ('IntersectionObserver' in window) {
            new IntersectionObserver(entries => {
                if (!entries[0]) return;
                visible = entries[0].isIntersecting;
                if (visible && !rafId) rafId = window.requestAnimationFrame(render);
            }, { threshold: 0.05 }).observe(cover);
        }
        resize();
        render();
    }

    // -------------------------------------------------------------------------
    // Phase 5.2: Lake Water Ripple & Swimming Koi Hero (from ThreeUI KoiStudies & RippleStudy)
    // -------------------------------------------------------------------------
    function initLakeRippleHero() {
        const hero = document.querySelector('.destination-page:not(.tour-page) .destination-hero');
        if (!hero) return;

        const canvas = document.createElement('canvas');
        canvas.className = 'scenic-backdrop-canvas';
        canvas.setAttribute('aria-hidden', 'true');
        hero.prepend(canvas);
        const ctx = canvas.getContext('2d');
        if (!ctx) return;

        let w = 1, h = 1, visible = true, rafId = 0, lastSpawn = 0;
        const ripples = [];
        const kois = [
            { x: 180, y: 140, angle: 0.3, speed: 36, color: 'rgba(196, 62, 52, 0.24)', size: 15, phase: 0 },
            { x: 420, y: 220, angle: 2.4, speed: 30, color: 'rgba(217, 130, 28, 0.24)', size: 13, phase: 2.1 },
            { x: 640, y: 120, angle: -1.1, speed: 33, color: 'rgba(164, 43, 54, 0.20)', size: 14, phase: 4.2 }
        ];

        const resize = () => {
            const rect = hero.getBoundingClientRect();
            w = Math.max(1, Math.round(rect.width));
            h = Math.max(1, Math.round(rect.height));
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = Math.round(w * dpr);
            canvas.height = Math.round(h * dpr);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        };

        const addRipple = (x, y, maxR = 85) => {
            if (ripples.length > 22) ripples.shift();
            ripples.push({ x, y, r: 4, maxR, alpha: 0.34 });
        };

        const drawKoi = (k, dt) => {
            k.phase += dt * 5.2;
            k.angle += Math.sin(k.phase * 0.35) * 0.45 * dt;
            k.x += Math.cos(k.angle) * k.speed * dt;
            k.y += Math.sin(k.angle) * k.speed * dt;
            const pad = 40;
            if (k.x < -pad) k.x = w + pad;
            else if (k.x > w + pad) k.x = -pad;
            if (k.y < -pad) k.y = h + pad;
            else if (k.y > h + pad) k.y = -pad;

            ctx.save();
            ctx.translate(k.x, k.y);
            ctx.rotate(k.angle);
            ctx.fillStyle = k.color;
            // Smooth fish body + swaying tail
            ctx.beginPath();
            ctx.ellipse(0, 0, k.size, k.size * 0.38, 0, 0, Math.PI * 2);
            ctx.fill();
            const tailSway = Math.sin(k.phase) * (k.size * 0.28);
            ctx.beginPath();
            ctx.moveTo(-k.size * 0.85, 0);
            ctx.lineTo(-k.size * 1.65, -k.size * 0.42 + tailSway);
            ctx.lineTo(-k.size * 1.45, tailSway * 0.5);
            ctx.lineTo(-k.size * 1.65, k.size * 0.42 + tailSway);
            ctx.closePath();
            ctx.fill();
            ctx.restore();
        };

        const render = now => {
            rafId = 0;
            ctx.clearRect(0, 0, w, h);

            const lakeGrad = ctx.createRadialGradient(w * 0.72, h * 0.45, 10, w * 0.72, h * 0.45, Math.max(w, h) * 0.75);
            lakeGrad.addColorStop(0, 'rgba(214, 234, 224, 0.38)');
            lakeGrad.addColorStop(1, 'rgba(251, 248, 241, 0)');
            ctx.fillStyle = lakeGrad;
            ctx.fillRect(0, 0, w, h);

            for (const k of kois) {
                drawKoi(k, 0.016);
                if (Math.random() < 0.018) addRipple(k.x, k.y, 46);
            }

            for (let i = ripples.length - 1; i >= 0; i -= 1) {
                const rp = ripples[i];
                rp.r += 0.95;
                rp.alpha *= 0.978;
                if (rp.r >= rp.maxR || rp.alpha < 0.015) {
                    ripples.splice(i, 1);
                    continue;
                }
                ctx.strokeStyle = `rgba(35, 68, 51, ${rp.alpha.toFixed(3)})`;
                ctx.lineWidth = 1.15;
                ctx.beginPath();
                ctx.arc(rp.x, rp.y, rp.r, 0, Math.PI * 2);
                ctx.stroke();
            }

            if (!preference.matches && visible && !document.hidden) {
                rafId = window.requestAnimationFrame(render);
            }
        };

        hero.addEventListener('pointermove', e => {
            const now = performance.now();
            if (now - lastSpawn < 75) return;
            lastSpawn = now;
            const r = hero.getBoundingClientRect();
            addRipple(e.clientX - r.left, e.clientY - r.top, 78);
        }, { passive: true });

        if ('ResizeObserver' in window) new ResizeObserver(resize).observe(hero);
        if ('IntersectionObserver' in window) {
            new IntersectionObserver(entries => {
                if (!entries[0]) return;
                visible = entries[0].isIntersecting;
                if (visible && !rafId) rafId = window.requestAnimationFrame(render);
            }, { threshold: 0.05 }).observe(hero);
        }
        resize();
        addRipple(w * 0.35, h * 0.5, 70);
        addRipple(w * 0.65, h * 0.4, 90);
        render(performance.now());
    }

    // -------------------------------------------------------------------------
    // Phase 5.3: Verlet Woven Cloth / Craft Village Simulation (from ThreeUI WovenCloth)
    // -------------------------------------------------------------------------
    function initWovenClothCover() {
        const cover = document.querySelector('.specialty-cover');
        if (!cover) return;

        const canvas = document.createElement('canvas');
        canvas.className = 'scenic-backdrop-canvas';
        canvas.setAttribute('aria-hidden', 'true');
        cover.prepend(canvas);
        const ctx = canvas.getContext('2d');
        if (!ctx) return;

        // Lightweight 2D Verlet woven fiber / rice-noodle drying rack simulation
        const COLS = 28, ROWS = 11;
        let w = 1, h = 1, visible = true, rafId = 0, t = 0;
        let pointerX = -999, pointerY = -999, pointerVx = 0, lastPx = 0;
        const nodes = [];

        const buildGrid = () => {
            nodes.length = 0;
            const padX = w * 0.04;
            const usableW = w * 0.92;
            const usableH = h * 0.78;
            for (let y = 0; y <= ROWS; y += 1) {
                for (let x = 0; x <= COLS; x += 1) {
                    const px = padX + (x / COLS) * usableW;
                    const py = h * 0.08 + (y / ROWS) * usableH;
                    nodes.push({
                        x: px, y: py,
                        ox: px, oy: py,
                        rx: px, ry: py,
                        pinned: y === 0
                    });
                }
            }
        };

        const resize = () => {
            const rect = cover.getBoundingClientRect();
            w = Math.max(1, Math.round(rect.width));
            h = Math.max(1, Math.round(rect.height));
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = Math.round(w * dpr);
            canvas.height = Math.round(h * dpr);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            buildGrid();
        };

        const idx = (x, y) => y * (COLS + 1) + x;

        const stepVerlet = () => {
            t += 0.022;
            pointerVx *= 0.9;
            for (let y = 1; y <= ROWS; y += 1) {
                const vf = y / ROWS;
                for (let x = 0; x <= COLS; x += 1) {
                    const n = nodes[idx(x, y)];
                    const vx = (n.x - n.ox) * 0.92;
                    const vy = (n.y - n.oy) * 0.92;
                    n.ox = n.x;
                    n.oy = n.y;
                    const windX = Math.sin(t + x * 0.28 - y * 0.35) * 0.38 * vf;
                    const windY = Math.cos(t * 0.7 + x * 0.2) * 0.14 * vf;
                    n.x += vx + windX + (n.rx - n.x) * 0.08;
                    n.y += vy + windY + (n.ry - n.y) * 0.08;

                    const dx = n.x - pointerX;
                    const dy = n.y - pointerY;
                    const d2 = dx * dx + dy * dy;
                    if (d2 < 120 * 120 && d2 > 1) {
                        const inf = (1 - Math.sqrt(d2) / 120) * vf;
                        n.x += pointerVx * 0.25 * inf;
                        n.y += 1.6 * inf;
                    }
                }
            }
        };

        const render = () => {
            rafId = 0;
            ctx.clearRect(0, 0, w, h);
            if (!preference.matches) stepVerlet();

            // Vertical woven threads (like drying rice-noodle sheets / brocade loom)
            ctx.strokeStyle = 'rgba(164, 114, 54, 0.11)';
            ctx.lineWidth = 1;
            ctx.beginPath();
            for (let x = 0; x <= COLS; x += 1) {
                for (let y = 0; y <= ROWS; y += 1) {
                    const n = nodes[idx(x, y)];
                    if (y === 0) ctx.moveTo(n.x, n.y);
                    else ctx.lineTo(n.x, n.y);
                }
            }
            ctx.stroke();

            // Horizontal weft threads
            ctx.strokeStyle = 'rgba(35, 68, 51, 0.08)';
            ctx.beginPath();
            for (let y = 0; y <= ROWS; y += 2) {
                for (let x = 0; x <= COLS; x += 1) {
                    const n = nodes[idx(x, y)];
                    if (x === 0) ctx.moveTo(n.x, n.y);
                    else ctx.lineTo(n.x, n.y);
                }
            }
            ctx.stroke();

            if (!preference.matches && visible && !document.hidden) {
                rafId = window.requestAnimationFrame(render);
            }
        };

        cover.addEventListener('pointermove', e => {
            const r = cover.getBoundingClientRect();
            const nx = e.clientX - r.left;
            pointerVx = clamp(nx - lastPx, -28, 28);
            pointerX = lastPx = nx;
            pointerY = e.clientY - r.top;
        }, { passive: true });
        cover.addEventListener('pointerleave', () => { pointerX = -999; pointerY = -999; });

        if ('ResizeObserver' in window) new ResizeObserver(resize).observe(cover);
        if ('IntersectionObserver' in window) {
            new IntersectionObserver(entries => {
                if (!entries[0]) return;
                visible = entries[0].isIntersecting;
                if (visible && !rafId) rafId = window.requestAnimationFrame(render);
            }, { threshold: 0.05 }).observe(cover);
        }
        resize();
        render();
    }

    // -------------------------------------------------------------------------
    // Phase 5.4: Emerald Horizon Lumina GLSL Shader (from ThreeUI EmeraldHorizonBackground)
    // -------------------------------------------------------------------------
    function initEmeraldHorizon() {
        if (!window.THREE) return;
        const THREE = window.THREE;
        const hosts = document.querySelectorAll('.about-cover, .tour-page .destination-hero, .editorial-masthead');
        if (!hosts.length) return;

        const VERT = `
            varying vec2 vUv;
            void main() {
                vUv = uv;
                gl_Position = vec4(position, 1.0);
            }
        `;
        const FRAG = `
            precision mediump float;
            uniform float u_time;
            uniform vec2 u_resolution;
            varying vec2 vUv;
            float hash(float n) { return fract(sin(n) * 1e4); }
            float noise(float x) {
                float i = floor(x);
                float f = fract(x);
                float u = f * f * (3.0 - 2.0 * f);
                return mix(hash(i), hash(i + 1.0), u);
            }
            void main() {
                vec2 st = gl_FragCoord.xy / max(u_resolution.xy, vec2(1.0));
                float wave1 = sin(st.x * 3.0 + u_time * 0.5) * 0.10;
                float wave2 = sin(st.x * 5.0 - u_time * 0.3) * 0.05;
                float intensity = smoothstep(0.55, -0.1, st.y + wave1 + wave2);
                float variation = noise(st.x * 2.0 + u_time * 0.1) * 0.5 + 0.5;
                intensity *= variation * 1.35;
                vec3 glow1 = vec3(0.14, 0.42, 0.26);
                vec3 glow2 = vec3(0.76, 0.54, 0.22);
                vec3 col = mix(glow1, glow2, clamp(st.x + sin(u_time * 0.2) * 0.35, 0.0, 1.0));
                float alpha = clamp(pow(intensity, 1.35) * 0.22, 0.0, 0.24);
                gl_FragColor = vec4(col, alpha);
            }
        `;

        hosts.forEach(host => {
            const canvas = document.createElement('canvas');
            canvas.className = 'scenic-backdrop-canvas';
            canvas.setAttribute('aria-hidden', 'true');
            host.prepend(canvas);

            let renderer;
            try {
                renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true });
            } catch (_) {
                canvas.remove();
                return;
            }
            renderer.setClearColor(0x000000, 0);
            const scene = new THREE.Scene();
            const camera = new THREE.OrthographicCamera(-1, 1, 1, -1, 0, 1);
            const uniforms = {
                u_time: { value: 0 },
                u_resolution: { value: new THREE.Vector2(1, 1) }
            };
            const material = new THREE.ShaderMaterial({
                vertexShader: VERT,
                fragmentShader: FRAG,
                uniforms,
                transparent: true,
                depthWrite: false,
                depthTest: false
            });
            scene.add(new THREE.Mesh(new THREE.PlaneGeometry(2, 2), material));

            let visible = true, frame = 0;
            const start = performance.now();
            const resize = () => {
                const bounds = host.getBoundingClientRect();
                const dpr = Math.min(window.devicePixelRatio || 1, 2);
                renderer.setPixelRatio(dpr);
                renderer.setSize(Math.max(1, bounds.width), Math.max(1, bounds.height), false);
                uniforms.u_resolution.value.set(bounds.width * dpr, bounds.height * dpr);
                renderer.render(scene, camera);
            };
            const tick = now => {
                frame = 0;
                if (!visible || document.hidden) return;
                uniforms.u_time.value = (now - start) * 0.001;
                renderer.render(scene, camera);
                if (!preference.matches) frame = window.requestAnimationFrame(tick);
            };
            if ('ResizeObserver' in window) new ResizeObserver(resize).observe(host);
            if ('IntersectionObserver' in window) {
                new IntersectionObserver(entries => {
                    if (!entries[0]) return;
                    visible = entries[0].isIntersecting;
                    if (visible && !frame && !preference.matches) frame = window.requestAnimationFrame(tick);
                }, { threshold: 0.05 }).observe(host);
            }
            resize();
            if (!preference.matches) frame = window.requestAnimationFrame(tick);
        });
    }

    // -------------------------------------------------------------------------
    // Phase 5.5: 3D Travel Guidebook / Sketchbook Dossier Cards (from ThreeUI BookshelfScene)
    // -------------------------------------------------------------------------
    function initGuidebookCards() {
        const cards = document.querySelectorAll(
            '.landing-topic-card, .editorial-topic-card, .season-topic-card, .destination-topic-card, .specialty-topic-card'
        );
        cards.forEach(card => {
            card.dataset.guidebookCard = 'true';
        });
    }

    initSeasonDaylightLandscape();
    initLakeRippleHero();
    initWovenClothCover();
    initEmeraldHorizon();
    initGuidebookCards();

    // Reading progress belongs to long articles. The text is always visible.
    if (!header) return;
    const article = document.querySelector('.reading-column');
    if (!article) return;
    const progress = document.createElement('div');
    progress.className = 'reading-progress';
    progress.setAttribute('aria-hidden', 'true');
    header.append(progress);
    let pending = false;

    function paint() {
        pending = false;
        if (preference.matches) {
            progress.hidden = true;
            return;
        }
        const rect = article.getBoundingClientRect();
        const viewport = window.innerHeight;
        const distance = rect.height - viewport + header.offsetHeight;
        progress.hidden = distance < 1 || rect.top >= header.offsetHeight || rect.bottom < header.offsetHeight;
        if (!progress.hidden) {
            const fraction = Math.max(0, Math.min(1, (header.offsetHeight - rect.top) / distance));
            progress.style.transform = `scaleX(${fraction})`;
        }
    }
    function schedule() {
        if (!pending) {
            pending = true;
            window.requestAnimationFrame(paint);
        }
    }
    window.addEventListener('scroll', schedule, { passive: true });
    window.addEventListener('resize', schedule);
    preference.addEventListener('change', schedule);
    if ('ResizeObserver' in window) new ResizeObserver(schedule).observe(article);
    paint();
})();
