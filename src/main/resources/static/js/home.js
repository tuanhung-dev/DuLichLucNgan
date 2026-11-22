const galleryDialog = document.querySelector("[data-gallery-dialog]");

if (galleryDialog && typeof galleryDialog.showModal === "function") {
    const galleryImage = galleryDialog.querySelector("[data-gallery-image]");
    const galleryCaption = galleryDialog.querySelector("[data-gallery-caption]");
    const closeButton = galleryDialog.querySelector("[data-gallery-close]");
    let activeLink;

    for (const link of document.querySelectorAll("[data-gallery-link]")) {
        link.addEventListener("click", event => {
            if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) {
                return;
            }

            event.preventDefault();
            activeLink = link;
            galleryImage.src = link.href;
            galleryImage.alt = link.querySelector("img").alt;
            galleryCaption.textContent = link.dataset.caption;
            galleryDialog.showModal();
        });
    }

    closeButton.addEventListener("click", () => galleryDialog.close());
    galleryDialog.addEventListener("close", () => {
        galleryImage.removeAttribute("src");
        activeLink?.focus();
    });
}
