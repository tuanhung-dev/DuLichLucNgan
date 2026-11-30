(() => {
    const dialog = document.querySelector('[data-gallery-dialog]');
    if (!dialog || typeof dialog.showModal !== 'function') return;

    const links = Array.from(document.querySelectorAll('[data-gallery-link]'));
    const image = dialog.querySelector('[data-gallery-image]');
    const loadingBadge = dialog.querySelector('[data-gallery-loading]');
    const titleEl = dialog.querySelector('[data-gallery-title]');
    const captionEl = dialog.querySelector('[data-gallery-caption]');
    const metaEl = dialog.querySelector('[data-gallery-meta]');
    const creditEl = dialog.querySelector('[data-gallery-credit]');
    const sourceLinkEl = dialog.querySelector('[data-gallery-source]');
    const controls = dialog.querySelector('[data-gallery-controls]');
    const previous = dialog.querySelector('[data-gallery-previous]');
    const next = dialog.querySelector('[data-gallery-next]');
    const counter = dialog.querySelector('[data-gallery-counter]');
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    let opener = null;
    let group = [];
    let wanted = 0;
    let shown = 0;
    let request = 0;
    let closeTimer;
    let touchStartX = null;
    let touchStartY = null;

    function fullSourceOf(link) {
        return link.dataset.galleryFullSrc || link.href;
    }

    function thumbSourceOf(link) {
        const thumbImg = link.querySelector('img');
        if (!thumbImg) return '';
        return thumbImg.currentSrc || thumbImg.getAttribute('src') || '';
    }

    function groupFor(link) {
        const key = link.dataset.galleryGroup;
        if (key) {
            return links.filter(item => item.dataset.galleryGroup === key);
        }
        const host = link.closest('section, article, main');
        if (host) {
            return links.filter(item => !item.dataset.galleryGroup && item.closest('section, article, main') === host);
        }
        return links.filter(item => !item.dataset.galleryGroup);
    }

    function setLoading(busy) {
        if (busy) {
            dialog.setAttribute('aria-busy', 'true');
        } else {
            dialog.removeAttribute('aria-busy');
        }
        if (loadingBadge) {
            loadingBadge.hidden = !busy;
        }
    }

    function renderMetadata(link, alt, failed = false) {
        const title = (link.dataset.galleryTitle || '').trim();
        const text = (link.dataset.caption || alt || '').trim();
        const credit = (link.dataset.galleryCredit || '').trim();
        const sourceUrl = (link.dataset.gallerySourceUrl || '').trim();
        const sourceLabel = (link.dataset.gallerySourceLabel || 'Nguồn ảnh').trim();

        if (titleEl) {
            titleEl.textContent = title;
            titleEl.hidden = !title;
        }
        if (captionEl) {
            captionEl.textContent = failed
                ? (text ? `${text} (Không tải được bản ảnh lớn.)` : 'Không tải được bản ảnh lớn.')
                : text;
        }
        if (creditEl) {
            creditEl.textContent = credit;
            creditEl.hidden = !credit;
        }
        if (sourceLinkEl) {
            if (sourceUrl) {
                sourceLinkEl.href = sourceUrl;
                sourceLinkEl.textContent = `${sourceLabel} ↗`;
                sourceLinkEl.hidden = false;
            } else {
                sourceLinkEl.removeAttribute('href');
                sourceLinkEl.hidden = true;
            }
        }
        if (metaEl) {
            metaEl.hidden = !credit && !sourceUrl;
        }
    }

    function prefetchNeighbors(index) {
        for (const neighborIndex of [index + 1, index - 1]) {
            if (neighborIndex >= 0 && neighborIndex < group.length) {
                const src = fullSourceOf(group[neighborIndex]);
                if (src) {
                    const preloader = new Image();
                    preloader.decoding = 'async';
                    preloader.src = src;
                }
            }
        }
    }

    function animateFrame(index, opening) {
        if (opening || reduceMotion.matches || !image.animate) return;
        const offset = index > shown ? '12px' : '-12px';
        image.getAnimations().forEach(animation => animation.cancel());
        image.animate([
            { opacity: .72, transform: `translateX(${offset})` },
            { opacity: 1, transform: 'translateX(0)' }
        ], { duration: 220, easing: 'cubic-bezier(.22, 1, .36, 1)' });
    }

    function showPhoto(index, opening = false) {
        if (index < 0 || index >= group.length || dialog.classList.contains('is-closing')) return;
        const link = group[index];
        const ticket = ++request;
        wanted = index;
        const alt = link.querySelector('img')?.alt || link.dataset.galleryTitle || '';
        const fullSrc = fullSourceOf(link);
        const thumbSrc = thumbSourceOf(link);
        const hasDistinctVariant = Boolean(thumbSrc && fullSrc && thumbSrc !== fullSrc);

        controls.hidden = group.length < 2;
        previous.setAttribute('aria-disabled', String(index === 0));
        next.setAttribute('aria-disabled', String(index === group.length - 1));

        function commit(resolvedSrc, failed = false) {
            if (ticket !== request || !dialog.open) return;
            image.src = resolvedSrc;
            image.alt = alt;
            renderMetadata(link, alt, failed);
            counter.textContent = `Ảnh ${index + 1} / ${group.length}`;
            setLoading(false);
            animateFrame(index, opening);
            shown = index;
            prefetchNeighbors(index);
        }

        if (opening) {
            if (hasDistinctVariant) {
                // Show lightweight tile immediately, then upgrade on demand to full resolution.
                image.src = thumbSrc;
                image.alt = alt;
                renderMetadata(link, alt, false);
                counter.textContent = `Ảnh ${index + 1} / ${group.length}`;
                shown = index;
                setLoading(true);
                const fullLoader = new Image();
                fullLoader.decoding = 'async';
                fullLoader.onload = () => commit(fullSrc, false);
                fullLoader.onerror = () => commit(thumbSrc, true);
                fullLoader.src = fullSrc;
            } else {
                commit(fullSrc, false);
            }
            return;
        }

        setLoading(true);
        const pending = new Image();
        pending.decoding = 'async';
        // Keep the previous image and its caption/credit synchronized until the requested frame is ready.
        pending.onload = () => commit(fullSrc, false);
        pending.onerror = () => commit(hasDistinctVariant ? thumbSrc : fullSrc, true);
        pending.src = fullSrc;
    }

    function finishClose() {
        window.clearTimeout(closeTimer);
        if (dialog.open) dialog.close();
    }

    function closeGallery() {
        if (!dialog.open || dialog.classList.contains('is-closing')) return;
        ++request;
        if (reduceMotion.matches) {
            finishClose();
            return;
        }
        dialog.classList.add('is-closing');
        closeTimer = window.setTimeout(finishClose, 140);
    }

    for (const link of links) {
        link.addEventListener('click', event => {
            if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.altKey || event.shiftKey) return;
            event.preventDefault();
            opener = link;
            group = groupFor(link);
            const startIndex = Math.max(0, group.indexOf(link));
            dialog.showModal();
            showPhoto(startIndex, true);
        });
    }

    previous.addEventListener('click', () => showPhoto(wanted - 1));
    next.addEventListener('click', () => showPhoto(wanted + 1));
    dialog.querySelector('[data-gallery-close]').addEventListener('click', closeGallery);
    dialog.addEventListener('click', event => {
        if (event.target === dialog) closeGallery();
    });
    dialog.addEventListener('cancel', event => {
        event.preventDefault();
        closeGallery();
    });
    dialog.addEventListener('keydown', event => {
        if (controls.hidden) return;
        if (event.key === 'ArrowLeft' || event.key === 'ArrowRight') {
            event.preventDefault();
            showPhoto(wanted + (event.key === 'ArrowLeft' ? -1 : 1));
        } else if (event.key === 'Home') {
            event.preventDefault();
            showPhoto(0);
        } else if (event.key === 'End') {
            event.preventDefault();
            showPhoto(group.length - 1);
        }
    });
    dialog.addEventListener('touchstart', event => {
        if (event.touches.length !== 1) return;
        touchStartX = event.touches[0].clientX;
        touchStartY = event.touches[0].clientY;
    }, { passive: true });
    dialog.addEventListener('touchend', event => {
        if (touchStartX === null || controls.hidden || event.changedTouches.length !== 1) return;
        const dx = event.changedTouches[0].clientX - touchStartX;
        const dy = event.changedTouches[0].clientY - touchStartY;
        touchStartX = null;
        touchStartY = null;
        if (Math.abs(dx) >= 45 && Math.abs(dy) <= 60) {
            showPhoto(wanted + (dx < 0 ? 1 : -1));
        }
    }, { passive: true });
    reduceMotion.addEventListener('change', () => {
        if (!reduceMotion.matches) return;
        image.getAnimations?.().forEach(animation => animation.cancel());
        if (dialog.classList.contains('is-closing')) finishClose();
    });
    dialog.addEventListener('close', () => {
        ++request;
        dialog.classList.remove('is-closing');
        image.getAnimations?.().forEach(animation => animation.cancel());
        setLoading(false);
        image.removeAttribute('src');
        if (opener && opener.isConnected && typeof opener.focus === 'function') {
            opener.focus({ preventScroll: true });
        }
    });
})();
