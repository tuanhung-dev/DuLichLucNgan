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
    let opener, group = [], wanted = 0, shown = 0, request = 0, closeTimer;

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
                const offset = index > shown ? '12px' : '-12px';
                image.getAnimations().forEach(animation => animation.cancel());
                image.animate([
                    { opacity: .72, transform: `translateX(${offset})` },
                    { opacity: 1, transform: 'translateX(0)' }
                ], { duration: 235, easing: 'cubic-bezier(.22, 1, .36, 1)' });
            }
            shown = index;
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
        image.getAnimations?.().forEach(animation => animation.cancel());
        if (dialog.classList.contains('is-closing')) finishClose();
    });
    dialog.addEventListener('close', () => {
        ++request;
        dialog.classList.remove('is-closing');
        image.getAnimations?.().forEach(animation => animation.cancel());
        dialog.removeAttribute('aria-busy');
        image.removeAttribute('src');
        opener?.focus({ preventScroll: true });
    });
})();
