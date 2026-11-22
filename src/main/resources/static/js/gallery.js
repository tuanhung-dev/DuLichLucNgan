(() => {
    const dialog = document.querySelector('[data-gallery-dialog]');
    if (!dialog || typeof dialog.showModal !== 'function') return;

    const links = Array.from(document.querySelectorAll('[data-gallery-link]'));
    const image = dialog.querySelector('[data-gallery-image]');
    const caption = dialog.querySelector('[data-gallery-caption]');
    const controls = dialog.querySelector('[data-gallery-controls]');
    const previous = dialog.querySelector('[data-gallery-previous]');
    const next = dialog.querySelector('[data-gallery-next]');
    const counter = dialog.querySelector('[data-gallery-counter]');
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    let opener, group = [], wanted = 0, request = 0, closeTimer;

    function showPhoto(index, opening = false) {
        if (index < 0 || index >= group.length || dialog.classList.contains('is-closing')) return;
        const link = group[index];
        const ticket = ++request;
        wanted = index;
        const alt = link.querySelector('img')?.alt || '';
        function commit() {
            if (ticket !== request || !dialog.open) return;
            image.src = link.href;
            image.alt = alt;
            caption.textContent = link.dataset.caption || alt;
            counter.textContent = `Ảnh ${index + 1} / ${group.length}`;
            dialog.removeAttribute('aria-busy');
            if (!opening && !reduceMotion.matches && image.animate) {
                for (const node of [image, caption]) {
                    node.getAnimations().forEach(animation => animation.cancel());
                    node.animate([{ opacity: .55 }, { opacity: 1 }], { duration: 160, easing: 'ease-out' });
                }
            }
        }
        controls.hidden = group.length < 2;
        previous.setAttribute('aria-disabled', String(index === 0));
        next.setAttribute('aria-disabled', String(index === group.length - 1));
        if (opening) { commit(); return; }
        dialog.setAttribute('aria-busy', 'true');
        const pending = new Image();
        // Keep the previous image and its caption together until the requested frame is ready.
        pending.onload = pending.onerror = commit;
        pending.src = link.href;
    }
    function finishClose() {
        window.clearTimeout(closeTimer);
        if (dialog.open) dialog.close();
    }
    function closeGallery() {
        if (!dialog.open || dialog.classList.contains('is-closing')) return;
        ++request;
        if (reduceMotion.matches) { finishClose(); return; }
        dialog.classList.add('is-closing');
        closeTimer = window.setTimeout(finishClose, 140);
    }
    for (const link of links) {
        link.addEventListener('click', event => {
            if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.altKey || event.shiftKey) return;
            event.preventDefault();
            opener = link;
            group = links.filter(item => item.dataset.galleryGroup === link.dataset.galleryGroup);
            dialog.showModal();
            showPhoto(group.indexOf(link), true);
        });
    }
    previous.addEventListener('click', () => showPhoto(wanted - 1));
    next.addEventListener('click', () => showPhoto(wanted + 1));
    dialog.querySelector('[data-gallery-close]').addEventListener('click', closeGallery);
    dialog.addEventListener('cancel', event => { event.preventDefault(); closeGallery(); });
    dialog.addEventListener('keydown', event => {
        if (!controls.hidden && (event.key === 'ArrowLeft' || event.key === 'ArrowRight')) {
            event.preventDefault();
            showPhoto(wanted + (event.key === 'ArrowLeft' ? -1 : 1));
        }
    });
    reduceMotion.addEventListener('change', () => {
        if (!reduceMotion.matches) return;
        for (const node of [image, caption]) node.getAnimations?.().forEach(animation => animation.cancel());
        if (dialog.classList.contains('is-closing')) finishClose();
    });
    dialog.addEventListener('close', () => {
        ++request;
        dialog.classList.remove('is-closing');
        dialog.removeAttribute('aria-busy');
        image.removeAttribute('src');
        opener?.focus({ preventScroll: true });
    });
})();

// -----------------------------------------------------------------------------
// Phase 3.2: Three.js WebGL 3D Cylindrical Helix Gallery (adapted from ThreeUI Gallery.tsx)
// -----------------------------------------------------------------------------
(() => {
    const stages = document.querySelectorAll('[data-threeui-gallery]');
    if (!stages.length || !window.THREE) return;

    const THREE = window.THREE;
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    const FALLBACK_IMAGES = [
        '/images/vuon-vai.webp',
        '/images/thu-hoach-vai.webp',
        '/images/ro-vai.webp',
        '/images/doi-ho.webp',
        '/images/gioi-thieu-luc-ngan.webp',
        '/images/cam.webp',
        '/images/mat-ong.webp',
        '/images/mi-gao.webp'
    ];

    function collectGalleryUrls() {
        const pageImgs = Array.from(document.querySelectorAll('[data-gallery-link] img'))
            .map(img => img.getAttribute('src'))
            .filter(Boolean);
        const unique = Array.from(new Set([...pageImgs, ...FALLBACK_IMAGES]));
        return unique.slice(0, 8);
    }

    const imageUrls = collectGalleryUrls();

    stages.forEach(host => {
        const canvas = host.querySelector('.threeui-gallery-canvas');
        if (!canvas) return;

        let renderer;
        try {
            renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true });
        } catch (_) {
            host.hidden = true;
            return;
        }
        renderer.setClearColor(0x000000, 0);
        if ('sRGBEncoding' in THREE) {
            renderer.outputEncoding = THREE.sRGBEncoding;
        }

        const scene = new THREE.Scene();
        const camera = new THREE.PerspectiveCamera(35, 1, 0.1, 100);
        camera.position.z = 16.2;

        const gallery = new THREE.Group();
        scene.add(gallery);

        const geometry = new THREE.CylinderGeometry(5, 5, 2.05, 64, 1, true, 0, Math.PI * 0.42);
        const loader = new THREE.TextureLoader();

        let hostVisible = true;
        let documentVisible = !document.hidden;
        let frame = 0;
        let elapsed = 0;
        let previousTime = 0;

        // Interactive laptop pointer drag & tilt state
        let isDragging = false;
        let dragStartX = 0;
        let dragStartY = 0;
        let userRotationY = 0;
        let targetRotationY = 0;
        let userOffsetY = 0;
        let targetOffsetY = 0;
        let hoverTiltX = 0;
        let targetTiltX = 0;

        const textures = imageUrls.map(url => {
            const texture = loader.load(url, () => {
                renderFrame();
            });
            if ('sRGBEncoding' in THREE) {
                texture.encoding = THREE.sRGBEncoding;
            }
            if (renderer.capabilities && typeof renderer.capabilities.getMaxAnisotropy === 'function') {
                texture.anisotropy = Math.min(8, renderer.capabilities.getMaxAnisotropy());
            }
            return texture;
        });

        const PANEL_COUNT = 16;
        const materials = Array.from({ length: PANEL_COUNT }, (_, index) => new THREE.MeshBasicMaterial({
            map: textures[index % textures.length],
            opacity: 0.92,
            side: THREE.DoubleSide,
            toneMapped: false,
            transparent: true
        }));

        materials.forEach((material, index) => {
            const panel = new THREE.Mesh(geometry, material);
            panel.position.y = (index - (PANEL_COUNT - 1) * 0.5) * 1.12;
            panel.rotation.y = (index / PANEL_COUNT) * Math.PI * 4;
            gallery.add(panel);
        });

        function clamp(v, min, max) {
            return Math.max(min, Math.min(max, v));
        }

        function renderFrame(time = performance.now()) {
            const dt = previousTime ? Math.min((time - previousTime) / 1000, 0.05) : 0.016;
            previousTime = time;
            if (!reduceMotion.matches && !isDragging) {
                elapsed += dt;
            }

            userRotationY += (targetRotationY - userRotationY) * 0.12;
            userOffsetY += (targetOffsetY - userOffsetY) * 0.12;
            hoverTiltX += (targetTiltX - hoverTiltX) * 0.1;

            gallery.rotation.y = elapsed * 0.24 + userRotationY;
            gallery.rotation.x = hoverTiltX;
            gallery.position.y = Math.sin(elapsed * 0.9) * 1.15 + userOffsetY;
            renderer.render(scene, camera);
        }

        function tick(time) {
            if (!hostVisible || !documentVisible) {
                frame = 0;
                previousTime = 0;
                return;
            }
            renderFrame(time);
            frame = window.requestAnimationFrame(tick);
        }

        function start() {
            if (reduceMotion.matches) {
                renderFrame(0);
                return;
            }
            if (!frame && hostVisible && documentVisible) {
                previousTime = 0;
                frame = window.requestAnimationFrame(tick);
            }
        }

        function stop() {
            if (frame) window.cancelAnimationFrame(frame);
            frame = 0;
            previousTime = 0;
        }

        function resize() {
            const bounds = host.getBoundingClientRect();
            const width = Math.max(1, Math.round(bounds.width));
            const height = Math.max(1, Math.round(bounds.height));
            renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
            renderer.setSize(width, height, false);
            camera.aspect = width / height;
            camera.updateProjectionMatrix();
            renderFrame();
        }

        host.addEventListener('pointerdown', event => {
            isDragging = true;
            dragStartX = event.clientX;
            dragStartY = event.clientY;
            host.classList.add('is-dragging');
            try { host.setPointerCapture(event.pointerId); } catch (_) {}
        });

        host.addEventListener('pointermove', event => {
            const rect = host.getBoundingClientRect();
            if (rect.width && rect.height) {
                const ny = (event.clientY - rect.top) / rect.height - 0.5;
                targetTiltX = clamp(ny * 0.28, -0.22, 0.22);
            }
            if (!isDragging) return;
            const dx = event.clientX - dragStartX;
            const dy = event.clientY - dragStartY;
            dragStartX = event.clientX;
            dragStartY = event.clientY;
            targetRotationY += dx * 0.0085;
            targetOffsetY = clamp(targetOffsetY - dy * 0.012, -2.4, 2.4);
        });

        const endDrag = () => {
            isDragging = false;
            host.classList.remove('is-dragging');
        };
        host.addEventListener('pointerup', endDrag);
        host.addEventListener('pointercancel', endDrag);
        host.addEventListener('pointerleave', () => {
            isDragging = false;
            targetTiltX = 0;
            host.classList.remove('is-dragging');
        });

        if ('ResizeObserver' in window) {
            new ResizeObserver(resize).observe(host);
        } else {
            window.addEventListener('resize', resize);
        }

        if ('IntersectionObserver' in window) {
            new IntersectionObserver(entries => {
                if (!entries[0]) return;
                hostVisible = entries[0].isIntersecting;
                if (hostVisible) start();
                else stop();
            }, { threshold: 0.05 }).observe(host);
        }

        document.addEventListener('visibilitychange', () => {
            documentVisible = !document.hidden;
            if (documentVisible) start();
            else stop();
        });

        resize();
        start();
    });
})();
