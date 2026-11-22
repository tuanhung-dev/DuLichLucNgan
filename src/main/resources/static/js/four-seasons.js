(() => {
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');

    const SEASON_PRESETS = {
        xuan: {
            kind: 'blossom',
            count: 44,
            colors: ['rgba(244, 194, 208, 0.72)', 'rgba(255, 236, 179, 0.68)', 'rgba(134, 209, 158, 0.56)'],
            vx: [8, 22],
            vy: [-18, -7],
            size: [3.2, 6.8],
            sway: 1.4
        },
        ha: {
            kind: 'sunmote',
            count: 52,
            colors: ['rgba(220, 58, 48, 0.52)', 'rgba(245, 166, 35, 0.64)', 'rgba(255, 224, 130, 0.72)'],
            vx: [-10, 14],
            vy: [-26, -10],
            size: [2.4, 6.4],
            sway: 1.1
        },
        thu: {
            kind: 'leaf',
            count: 38,
            colors: ['rgba(217, 119, 6, 0.62)', 'rgba(180, 83, 9, 0.54)', 'rgba(245, 198, 105, 0.66)'],
            vx: [20, 44],
            vy: [6, 18],
            size: [4.0, 7.6],
            sway: 2.1
        },
        dong: {
            kind: 'mist',
            count: 36,
            colors: ['rgba(255, 255, 255, 0.62)', 'rgba(214, 228, 232, 0.56)', 'rgba(234, 179, 8, 0.48)'],
            vx: [-8, 10],
            vy: [-9, 7],
            size: [6.0, 16.0],
            sway: 0.85
        }
    };

    function createSeasonAtmosphere(calendar) {
        const panelsWrap = calendar.querySelector('.four-seasons-panels');
        if (!panelsWrap) return () => {};

        const canvas = document.createElement('canvas');
        canvas.className = 'four-seasons-atmosphere';
        canvas.setAttribute('aria-hidden', 'true');
        panelsWrap.prepend(canvas);
        const ctx = canvas.getContext('2d');

        let currentSeason = 'ha';
        let width = 1;
        let height = 1;
        let visible = true;
        let rafId = 0;
        let lastTime = 0;
        let particles = [];
        const pointer = { x: -999, y: -999, vx: 0, vy: 0, lastX: 0, lastY: 0 };

        function rand(min, max) {
            return min + Math.random() * (max - min);
        }

        function spawnParticle(preset, randomY = true) {
            return {
                x: Math.random() * width,
                y: randomY ? Math.random() * height : (preset.vy[1] < 0 ? height + 12 : -12),
                vx: rand(preset.vx[0], preset.vx[1]),
                vy: rand(preset.vy[0], preset.vy[1]),
                r: rand(preset.size[0], preset.size[1]),
                color: preset.colors[(Math.random() * preset.colors.length) | 0],
                phase: Math.random() * Math.PI * 2,
                spin: rand(-1.8, 1.8),
                angle: Math.random() * Math.PI * 2
            };
        }

        function rebuildParticles() {
            const preset = SEASON_PRESETS[currentSeason] || SEASON_PRESETS.ha;
            particles = Array.from({ length: preset.count }, () => spawnParticle(preset, true));
        }

        function resize() {
            const rect = panelsWrap.getBoundingClientRect();
            width = Math.max(1, Math.round(rect.width));
            height = Math.max(1, Math.round(rect.height));
            const dpr = Math.min(window.devicePixelRatio || 1, 2);
            canvas.width = Math.round(width * dpr);
            canvas.height = Math.round(height * dpr);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            if (!particles.length) rebuildParticles();
        }

        function drawFrame(now) {
            rafId = 0;
            if (reduceMotion.matches || !visible || document.hidden) {
                ctx.clearRect(0, 0, width, height);
                return;
            }
            const dt = lastTime ? Math.min((now - lastTime) / 1000, 0.05) : 0.016;
            lastTime = now;
            const preset = SEASON_PRESETS[currentSeason] || SEASON_PRESETS.ha;

            ctx.clearRect(0, 0, width, height);
            pointer.vx *= 0.92;
            pointer.vy *= 0.92;

            for (const p of particles) {
                p.phase += dt * 1.9;
                p.angle += p.spin * dt;
                p.x += (p.vx + Math.sin(p.phase) * 10 * preset.sway) * dt;
                p.y += (p.vy + Math.cos(p.phase * 0.8) * 6 * preset.sway) * dt;

                const dx = p.x - pointer.x;
                const dy = p.y - pointer.y;
                const distSq = dx * dx + dy * dy;
                if (distSq < 130 * 130 && distSq > 1) {
                    const influence = 1 - Math.sqrt(distSq) / 130;
                    p.x += (pointer.vx * 0.35 + (dx / Math.sqrt(distSq)) * 28) * influence * dt;
                    p.y += (pointer.vy * 0.35 + (dy / Math.sqrt(distSq)) * 28) * influence * dt;
                }

                if (p.x > width + 24) p.x = -20;
                else if (p.x < -24) p.x = width + 20;
                if (p.y > height + 24) p.y = -20;
                else if (p.y < -24) p.y = height + 20;

                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate(p.angle);
                ctx.fillStyle = p.color;

                if (preset.kind === 'blossom' || preset.kind === 'leaf') {
                    ctx.beginPath();
                    ctx.ellipse(0, 0, p.r, p.r * 0.56, 0, 0, Math.PI * 2);
                    ctx.fill();
                } else if (preset.kind === 'mist') {
                    const grad = ctx.createRadialGradient(0, 0, 0, 0, 0, p.r);
                    grad.addColorStop(0, p.color);
                    grad.addColorStop(1, 'rgba(255, 255, 255, 0)');
                    ctx.fillStyle = grad;
                    ctx.beginPath();
                    ctx.arc(0, 0, p.r, 0, Math.PI * 2);
                    ctx.fill();
                } else {
                    ctx.beginPath();
                    ctx.arc(0, 0, p.r * (0.75 + 0.25 * Math.sin(p.phase * 1.4)), 0, Math.PI * 2);
                    ctx.fill();
                }
                ctx.restore();
            }

            rafId = window.requestAnimationFrame(drawFrame);
        }

        function startLoop() {
            if (!rafId && !reduceMotion.matches && visible && !document.hidden) {
                lastTime = 0;
                rafId = window.requestAnimationFrame(drawFrame);
            }
        }

        panelsWrap.addEventListener('pointermove', event => {
            const rect = panelsWrap.getBoundingClientRect();
            const nx = event.clientX - rect.left;
            const ny = event.clientY - rect.top;
            pointer.vx = clamp((nx - pointer.lastX) * 14, -220, 220);
            pointer.vy = clamp((ny - pointer.lastY) * 14, -220, 220);
            pointer.x = pointer.lastX = nx;
            pointer.y = pointer.lastY = ny;
        }, { passive: true });

        panelsWrap.addEventListener('pointerleave', () => {
            pointer.x = -999;
            pointer.y = -999;
        });

        function clamp(v, min, max) {
            return Math.max(min, Math.min(max, v));
        }

        if ('ResizeObserver' in window) {
            new ResizeObserver(resize).observe(panelsWrap);
        } else {
            window.addEventListener('resize', resize);
        }

        if ('IntersectionObserver' in window) {
            new IntersectionObserver(entries => {
                if (!entries[0]) return;
                visible = entries[0].isIntersecting;
                if (visible) startLoop();
            }, { threshold: 0.05 }).observe(calendar);
        }

        document.addEventListener('visibilitychange', () => {
            if (!document.hidden) startLoop();
        });
        reduceMotion.addEventListener('change', () => {
            if (reduceMotion.matches) ctx.clearRect(0, 0, width, height);
            else startLoop();
        });

        resize();
        startLoop();

        return nextSeason => {
            const normalized = String(nextSeason || 'ha').toLowerCase();
            currentSeason = SEASON_PRESETS[normalized] ? normalized : 'ha';
            calendar.dataset.activeSeason = currentSeason;
            resize();
            rebuildParticles();
            startLoop();
        };
    }

    for (const calendar of document.querySelectorAll('[data-four-seasons]')) {
        const tabs = Array.from(calendar.querySelectorAll('[data-season-tab]'));
        const panels = new Map(Array.from(calendar.querySelectorAll('[data-season-panel]'), panel => [panel.dataset.seasonPanel, panel]));
        if (!tabs.length || tabs.some(tab => !panels.has(tab.dataset.seasonTab))) continue;
        calendar.querySelector('.four-seasons-tabs').setAttribute('role', 'tablist');
        const setAtmosphereSeason = createSeasonAtmosphere(calendar);
        let active;

        function select(tab) {
            if (tab === active) return;
            for (const candidate of tabs) {
                const chosen = candidate === tab;
                candidate.setAttribute('aria-selected', String(chosen));
                candidate.tabIndex = chosen ? 0 : -1;
                candidate.classList.toggle('is-active', chosen);
                const panel = panels.get(candidate.dataset.seasonTab);
                panel.hidden = !chosen;
                panel.classList.toggle('is-entering', chosen && Boolean(active));
            }
            active = tab;
            setAtmosphereSeason(tab.dataset.seasonTab);
        }
        for (const [index, tab] of tabs.entries()) {
            tab.setAttribute('role', 'tab');
            panels.get(tab.dataset.seasonTab).setAttribute('role', 'tabpanel');
            tab.addEventListener('click', event => {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                select(tab);
            });
            tab.addEventListener('keydown', event => {
                const targets = {
                    ArrowLeft: (index + tabs.length - 1) % tabs.length,
                    ArrowRight: (index + 1) % tabs.length,
                    Home: 0,
                    End: tabs.length - 1,
                    ' ': index
                };
                if (!Object.hasOwn(targets, event.key)) return;
                event.preventDefault();
                const target = tabs[targets[event.key]];
                target.focus();
                select(target);
            });
        }
        const linked = tabs.find(tab => tab.hash === window.location.hash);
        select(linked || tabs.find(tab => tab.dataset.current === 'true') || tabs[0]);
    }
})();
