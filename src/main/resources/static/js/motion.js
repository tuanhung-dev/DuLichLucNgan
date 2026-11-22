(() => {
    if (!('IntersectionObserver' in window)) return;

    const observer = new IntersectionObserver(entries => {
        for (const entry of entries) {
            if (!entry.isIntersecting) continue;
            entry.target.classList.add('is-in-view');
            observer.unobserve(entry.target);
        }
    }, { threshold: .12 });

    // Only the selected story photographs move. The caption and text are always readable.
    for (const photo of document.querySelectorAll('figure[data-story-image]')) {
        observer.observe(photo);
    }
})();
