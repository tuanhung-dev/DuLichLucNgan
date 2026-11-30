(() => {
    const header = document.querySelector("[data-site-header]");
    const menuToggle = header?.querySelector("[data-menu-toggle]");

    if (menuToggle) {
        const menu = document.getElementById(menuToggle.getAttribute("aria-controls"));
        const mobileWidth = window.matchMedia("(max-width: 78rem)");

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

        menu?.addEventListener("click", event => {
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
            if (event.matches && menu?.contains(document.activeElement)) menuToggle.focus();
        });
        header.dataset.menuReady = "true";
    }

    if (header) {
        const syncHeaderScroll = () => {
            header.classList.toggle("is-scrolled", window.scrollY > 24);
        };
        syncHeaderScroll();
        window.addEventListener("scroll", syncHeaderScroll, { passive: true });
    }

    // Warm Dark Mode (Sáng / Chiều tà)
    const themeBtn = document.querySelector("[data-theme-toggle]");
    if (themeBtn) {
        const icon = themeBtn.querySelector("[data-theme-icon]");
        const syncThemeUi = () => {
            const twilight = document.documentElement.getAttribute("data-theme") === "twilight";
            themeBtn.setAttribute("aria-pressed", String(twilight));
            if (icon) {
                icon.className = twilight ? "fa-regular fa-sun" : "fa-regular fa-moon";
            }
            themeBtn.title = twilight ? "Chuyển về chế độ Sáng (Giấy lụa)" : "Chuyển sang chế độ Chiều tà (Rừng đêm ấm)";
        };
        syncThemeUi();
        themeBtn.addEventListener("click", () => {
            const nextTwilight = document.documentElement.getAttribute("data-theme") !== "twilight";
            if (nextTwilight) {
                document.documentElement.setAttribute("data-theme", "twilight");
            } else {
                document.documentElement.removeAttribute("data-theme");
            }
            try {
                localStorage.setItem("lucngan-theme", nextTwilight ? "twilight" : "light");
            } catch (e) {}
            syncThemeUi();
        });
    }

    // Quick Search Modal (Ctrl+K / Cmd+K)
    const searchDialog = document.querySelector("[data-quick-search-dialog]");
    const searchOpenBtn = document.querySelector("[data-quick-search-open]");
    if (searchDialog && searchOpenBtn) {
        const input = searchDialog.querySelector("[data-quick-search-input]");
        const closeBtn = searchDialog.querySelector("[data-quick-search-close]");
        const resultsEl = searchDialog.querySelector("[data-quick-search-results]");
        const chips = Array.from(searchDialog.querySelectorAll("[data-quick-search-filter]"));

        let catalog = null;
        let loading = false;
        let activeType = "all";
        let activeIndex = 0;
        let filteredItems = [];

        function normalizeVi(str) {
            return (str || "")
                .normalize("NFD")
                .replace(/[\u0300-\u036f]/g, "")
                .replace(/[đĐ]/g, "d")
                .toLowerCase()
                .trim();
        }

        function escapeHtml(str) {
            return String(str || "")
                .replace(/&/g, "&amp;")
                .replace(/</g, "&lt;")
                .replace(/>/g, "&gt;")
                .replace(/"/g, "&quot;");
        }

        async function ensureCatalog() {
            if (catalog || loading) return;
            loading = true;
            resultsEl.innerHTML = '<p class="quick-search-empty">Đang tải danh mục khám phá Lục Ngạn...</p>';
            try {
                const res = await fetch("/tim-kiem-nhanh", { headers: { "Accept": "application/json" } });
                catalog = res.ok ? await res.json() : [];
            } catch (e) {
                catalog = [];
            } finally {
                loading = false;
                renderResults();
            }
        }

        function renderResults() {
            if (!catalog) return;
            const q = normalizeVi(input.value);
            filteredItems = catalog.filter(item => {
                if (activeType !== "all" && item.type !== activeType) return false;
                if (!q) return true;
                const haystack = normalizeVi(item.title + " " + item.meta + " " + item.badge);
                return haystack.includes(q);
            }).slice(0, 12);

            if (activeIndex >= filteredItems.length) activeIndex = 0;

            if (!filteredItems.length) {
                resultsEl.innerHTML = '<p class="quick-search-empty">Không tìm thấy mục phù hợp. Thử từ khóa khác như "vải thiều", "Cấm Sơn", "mì Chũ"...</p>';
                return;
            }

            resultsEl.innerHTML = filteredItems.map((item, idx) => `
                <a class="quick-search-item${idx === activeIndex ? " is-selected" : ""}"
                   href="${escapeHtml(item.url)}" role="option" aria-selected="${idx === activeIndex}"
                   data-search-idx="${idx}">
                    <img src="${escapeHtml(item.image)}" alt="" width="56" height="42" loading="lazy" decoding="async">
                    <div class="quick-search-item-copy">
                        <strong>${escapeHtml(item.title)}</strong>
                        <small>${escapeHtml(item.meta)}</small>
                    </div>
                    <span class="quick-search-badge">${escapeHtml(item.badge)}</span>
                </a>
            `).join("");
        }

        function openSearch() {
            if (typeof searchDialog.showModal === "function") {
                if (!searchDialog.open) searchDialog.showModal();
            } else {
                searchDialog.setAttribute("open", "");
            }
            ensureCatalog();
            renderResults();
            requestAnimationFrame(() => input?.focus());
        }

        function closeSearch() {
            if (typeof searchDialog.close === "function" && searchDialog.open) {
                searchDialog.close();
            } else {
                searchDialog.removeAttribute("open");
            }
        }

        searchOpenBtn.addEventListener("click", openSearch);
        closeBtn?.addEventListener("click", closeSearch);

        searchDialog.addEventListener("click", event => {
            if (event.target === searchDialog) closeSearch();
        });

        input?.addEventListener("input", () => {
            activeIndex = 0;
            renderResults();
        });

        chips.forEach(chip => {
            chip.addEventListener("click", () => {
                activeType = chip.dataset.quickSearchFilter || "all";
                chips.forEach(c => c.classList.toggle("is-active", c === chip));
                activeIndex = 0;
                renderResults();
                input?.focus();
            });
        });

        resultsEl?.addEventListener("pointermove", event => {
            const row = event.target.closest("[data-search-idx]");
            if (!row) return;
            const idx = Number(row.dataset.searchIdx);
            if (!Number.isNaN(idx) && idx !== activeIndex) {
                activeIndex = idx;
                Array.from(resultsEl.children).forEach((el, i) => {
                    el.classList.toggle("is-selected", i === activeIndex);
                    el.setAttribute("aria-selected", String(i === activeIndex));
                });
            }
        });

        searchDialog.addEventListener("keydown", event => {
            if (!filteredItems.length) return;
            if (event.key === "ArrowDown") {
                event.preventDefault();
                activeIndex = (activeIndex + 1) % filteredItems.length;
                renderResults();
                resultsEl.children[activeIndex]?.scrollIntoView({ block: "nearest" });
            } else if (event.key === "ArrowUp") {
                event.preventDefault();
                activeIndex = (activeIndex - 1 + filteredItems.length) % filteredItems.length;
                renderResults();
                resultsEl.children[activeIndex]?.scrollIntoView({ block: "nearest" });
            } else if (event.key === "Enter" && document.activeElement === input) {
                const chosen = filteredItems[activeIndex];
                if (chosen?.url) {
                    event.preventDefault();
                    window.location.href = chosen.url;
                }
            }
        });

        document.addEventListener("keydown", event => {
            const key = event.key?.toLowerCase();
            if ((event.ctrlKey || event.metaKey) && key === "k") {
                event.preventDefault();
                if (searchDialog.open) closeSearch();
                else openSearch();
            }
        });
    }

    // Show / Hide Password toggle on Split-Screen Auth
    document.querySelectorAll("[data-password-toggle]").forEach(btn => {
        btn.addEventListener("click", () => {
            const targetId = btn.dataset.passwordToggle;
            const field = targetId ? document.getElementById(targetId) : null;
            if (!field) return;
            const reveal = field.type === "password";
            field.type = reveal ? "text" : "password";
            btn.setAttribute("aria-pressed", String(reveal));
            const icon = btn.querySelector("i");
            if (icon) {
                icon.className = reveal ? "fa-regular fa-eye-slash" : "fa-regular fa-eye";
            }
        });
    });

    // 1-Click Copy Booking Reference Code on Boarding Pass Tickets
    document.querySelectorAll("[data-copy-code]").forEach(btn => {
        btn.addEventListener("click", async () => {
            const code = btn.dataset.copyCode || "";
            if (!code) return;
            try {
                await navigator.clipboard.writeText(code);
            } catch (e) {
                const ta = document.createElement("textarea");
                ta.value = code;
                ta.style.position = "fixed";
                ta.style.opacity = "0";
                document.body.appendChild(ta);
                ta.select();
                document.execCommand("copy");
                ta.remove();
            }
            const label = btn.querySelector("span");
            if (label) {
                const prev = label.textContent;
                label.textContent = "Đã sao chép";
                setTimeout(() => { label.textContent = prev; }, 1800);
            }
        });
    });
})();
