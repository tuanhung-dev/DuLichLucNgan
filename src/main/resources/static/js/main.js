const header = document.querySelector("[data-site-header]");
const menuToggle = header?.querySelector("[data-menu-toggle]");

if (menuToggle) {
    const menu = document.getElementById(menuToggle.getAttribute("aria-controls"));
    const mobileWidth = window.matchMedia("(max-width: 58rem)");

    function closeMenu() {
        menuToggle.setAttribute("aria-expanded", "false");
    }

    menuToggle.addEventListener("click", () => {
        const open = menuToggle.getAttribute("aria-expanded") === "true";
        menuToggle.setAttribute("aria-expanded", String(!open));
    });

    header.addEventListener("keydown", event => {
        if (event.key === "Escape" && menuToggle.getAttribute("aria-expanded") === "true") {
            closeMenu();
            menuToggle.focus();
        }
    });

    menu.addEventListener("click", event => {
        if (event.target.closest("a")) closeMenu();
    });
    document.addEventListener("click", event => {
        if (!header.contains(event.target)) closeMenu();
    });
    header.addEventListener("focusout", event => {
        if (!header.contains(event.relatedTarget)) closeMenu();
    });
    mobileWidth.addEventListener("change", event => {
        closeMenu();
        if (event.matches && menu.contains(document.activeElement)) menuToggle.focus();
    });
    header.dataset.menuReady = "true";
}
