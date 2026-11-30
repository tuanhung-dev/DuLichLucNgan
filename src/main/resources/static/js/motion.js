(() => {
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const finePointer = window.matchMedia("(pointer: fine)").matches;

    if ("IntersectionObserver" in window) {
        const storyObserver = new IntersectionObserver(entries => {
            for (const entry of entries) {
                if (!entry.isIntersecting) continue;
                entry.target.classList.add("is-in-view");
                storyObserver.unobserve(entry.target);
            }
        }, { threshold: 0.12 });

        for (const photo of document.querySelectorAll("figure[data-story-image]")) {
            storyObserver.observe(photo);
        }
    }

    const motionApi = {
        animateSeasonPanel(panel) {
            if (!panel || reducedMotion || !window.gsap) return;
            const copy = panel.querySelector(".four-seasons-panel-copy");
            const photo = panel.querySelector(".four-seasons-photo img");
            if (copy) {
                window.gsap.fromTo(copy,
                    { autoAlpha: 0, y: 14 },
                    { autoAlpha: 1, y: 0, duration: 0.4, ease: "power2.out", clearProps: "transform,opacity,visibility" });
            }
            if (photo) {
                window.gsap.fromTo(photo,
                    { autoAlpha: 0.55, scale: 1.04, x: 10 },
                    { autoAlpha: 1, scale: 1, x: 0, duration: 0.5, ease: "power3.out", clearProps: "transform,opacity,visibility" });
            }
        },
        animateBookingPreview(previewBox, badge, pricingEl, tierChanged) {
            if (!previewBox || reducedMotion || !window.gsap) return;
            if (tierChanged && badge) {
                window.gsap.fromTo(badge,
                    { scale: 0.9, autoAlpha: 0.6 },
                    { scale: 1, autoAlpha: 1, duration: 0.34, ease: "back.out(1.7)", clearProps: "transform,opacity,visibility" });
                window.gsap.fromTo(previewBox,
                    { boxShadow: "0 0 0 4px rgba(163, 44, 56, 0.18)" },
                    { boxShadow: "0 0 0 0 rgba(163, 44, 56, 0)", duration: 0.55, ease: "power2.out", clearProps: "boxShadow" });
            }
            if (pricingEl) {
                window.gsap.fromTo(pricingEl,
                    { y: 5, autoAlpha: 0.45 },
                    { y: 0, autoAlpha: 1, duration: 0.24, ease: "power2.out", clearProps: "transform,opacity,visibility" });
            }
        },
        flashFields(elements) {
            for (const el of elements) {
                if (!el) continue;
                el.classList.remove("is-field-flash");
                void el.offsetWidth;
                el.classList.add("is-field-flash");
            }
        }
    };

    window.LucNganMotion = motionApi;

    if (reducedMotion || !window.gsap || !window.ScrollTrigger || document.body?.classList.contains("admin-body")) {
        return;
    }

    const { gsap, ScrollTrigger } = window;
    gsap.registerPlugin(ScrollTrigger);
    ScrollTrigger.config({ ignoreMobileResize: true });
    const compactViewport = window.matchMedia("(max-width: 640px)").matches;
    document.documentElement.classList.add("has-gsap");

    function initProgressBar() {
        if (document.querySelector(".site-scroll-progress")) return;
        const bar = document.createElement("div");
        bar.className = "site-scroll-progress";
        bar.setAttribute("aria-hidden", "true");
        document.body.prepend(bar);
        gsap.to(bar, {
            scaleX: 1,
            ease: "none",
            scrollTrigger: {
                trigger: document.documentElement,
                start: "top top",
                end: "max",
                scrub: 0.12
            }
        });
    }

    function initHeroEntrance() {
        const homeCopy = document.querySelectorAll(".landing-cover-copy > *");
        if (homeCopy.length) {
            gsap.from(homeCopy, {
                y: 18,
                opacity: 0,
                duration: 0.62,
                stagger: 0.085,
                ease: "power3.out",
                clearProps: "transform,opacity"
            });
        }

        const heroCopy = document.querySelectorAll(
            ".destination-hero-copy > *, .specialty-cover-copy > *, .season-cover-copy > *, " +
            ".about-cover-copy > *, .booking-heading > div, .account-hero > div"
        );
        if (heroCopy.length) {
            gsap.from(heroCopy, {
                y: 18,
                opacity: 0,
                duration: 0.55,
                stagger: 0.075,
                ease: "power3.out",
                clearProps: "transform,opacity"
            });
        }

        const heroMedia = document.querySelectorAll(
            ".destination-hero figure:not([data-curtain-reveal]), .specialty-cover-photos figure:not([data-curtain-reveal]), " +
            ".season-cover-photo, .editorial-masthead-photo, .about-cover-photo"
        );
        if (heroMedia.length) {
            gsap.from(heroMedia, {
                y: 20,
                scale: 0.98,
                opacity: 0,
                duration: 0.68,
                stagger: 0.1,
                ease: "power3.out",
                clearProps: "transform,opacity"
            });
        }

        const authCard = document.querySelector(".auth-card");
        if (authCard) {
            gsap.from(authCard, {
                y: 20,
                scale: 0.985,
                opacity: 0,
                duration: 0.48,
                ease: "power3.out",
                clearProps: "transform,opacity"
            });
        }
    }

    function initCurtainReveals() {
        if (compactViewport) return;
        const figures = document.querySelectorAll("[data-curtain-reveal]");
        for (const fig of figures) {
            const img = fig.querySelector("img");
            const aboveFold = fig.getBoundingClientRect().top < window.innerHeight * 0.9;
            const tlConfig = aboveFold
                ? {}
                : { scrollTrigger: { trigger: fig, start: "top 88%", once: true } };
            const tl = gsap.timeline(tlConfig);
            tl.fromTo(fig,
                { clipPath: "inset(0 0 9% 0)", opacity: 0.85 },
                { clipPath: "inset(0 0 0% 0)", opacity: 1, duration: 0.86, ease: "power3.out", clearProps: "clipPath,opacity" },
                0);
            if (img) {
                tl.fromTo(img,
                    { scale: 1.075 },
                    { scale: 1, duration: 1.05, ease: "power3.out", clearProps: "transform" },
                    0);
            }
        }
    }

    function initCoverParallax() {
        if (window.matchMedia("(max-width: 760px)").matches) return;
        const parallaxImages = document.querySelectorAll(
            ".landing-cover-image img, .destination-hero figure img, " +
            ".specialty-cover-photos .cover-photo-main img, .season-cover-photo img, " +
            ".about-cover-photo img, figure[data-story-image] img"
        );
        for (const img of parallaxImages) {
            const container = img.closest("figure, .landing-cover-image") || img.parentElement;
            if (!container) continue;
            container.style.overflow = "hidden";
            gsap.fromTo(img,
                { yPercent: -3 },
                {
                    yPercent: 4,
                    ease: "none",
                    scrollTrigger: {
                        trigger: container,
                        start: "top bottom",
                        end: "bottom top",
                        scrub: 0.6
                    }
                });
        }
    }

    function initScrollTimelines() {
        const lists = document.querySelectorAll("[data-scroll-timeline]");
        for (const list of lists) {
            const items = Array.from(list.children).filter(el => el.tagName === "LI");
            if (!items.length) continue;

            if (list.closest(".tour-day")) {
                list.classList.add("has-motion-timeline");
                const fill = document.createElement("span");
                fill.className = "motion-timeline-fill";
                fill.setAttribute("aria-hidden", "true");
                list.prepend(fill);

                gsap.fromTo(fill,
                    { scaleY: 0 },
                    {
                        scaleY: 1,
                        ease: "none",
                        scrollTrigger: {
                            trigger: list,
                            start: "top 78%",
                            end: "bottom 65%",
                            scrub: 0.28
                        }
                    });
            }

            items.forEach(item => {
                ScrollTrigger.create({
                    trigger: item,
                    start: "top 80%",
                    onEnter: () => item.classList.add("is-active-stop")
                });
            });
        }
    }

    function initSlidingTabs() {
        const tabBars = document.querySelectorAll(".four-seasons-tabs");
        for (const bar of tabBars) {
            const tabs = Array.from(bar.querySelectorAll("[data-season-tab]"));
            if (!tabs.length) continue;

            bar.style.position = "relative";
            const pill = document.createElement("span");
            pill.className = "motion-tab-indicator";
            pill.setAttribute("aria-hidden", "true");
            bar.prepend(pill);

            function movePill(tab, instant) {
                if (!tab) return;
                const barRect = bar.getBoundingClientRect();
                const tabRect = tab.getBoundingClientRect();
                const left = tabRect.left - barRect.left + bar.scrollLeft;
                const top = tabRect.top - barRect.top;
                const props = {
                    x: left,
                    y: top,
                    width: tabRect.width,
                    height: tabRect.height,
                    opacity: 1
                };
                if (instant) {
                    gsap.set(pill, props);
                } else {
                    gsap.to(pill, { ...props, duration: 0.34, ease: "power3.out", overwrite: "auto" });
                }
            }

            const sync = (instant = false) => {
                const active = tabs.find(t => t.classList.contains("is-active") || t.getAttribute("aria-selected") === "true") || tabs[0];
                movePill(active, instant);
            };

            requestAnimationFrame(() => sync(true));
            tabs.forEach(tab => {
                tab.addEventListener("click", () => requestAnimationFrame(() => sync(false)));
                tab.addEventListener("keydown", () => requestAnimationFrame(() => sync(false)));
            });
            window.addEventListener("resize", () => sync(true), { passive: true });
            window.addEventListener("hashchange", () => requestAnimationFrame(() => sync(false)));
        }
    }

    function initMagneticButtons() {
        if (!finePointer) return;
        const buttons = document.querySelectorAll("[data-magnetic]");
        for (const btn of buttons) {
            btn.addEventListener("pointermove", event => {
                const rect = btn.getBoundingClientRect();
                const dx = ((event.clientX - rect.left) / rect.width - 0.5) * 8;
                const dy = ((event.clientY - rect.top) / rect.height - 0.5) * 6;
                gsap.to(btn, { x: dx, y: dy, duration: 0.25, ease: "power2.out", overwrite: "auto" });
            });
            btn.addEventListener("pointerleave", () => {
                gsap.to(btn, { x: 0, y: 0, duration: 0.45, ease: "elastic.out(1, 0.55)", overwrite: "auto" });
            });
        }
    }

    function batchReveal(selectors, options = {}) {
        const all = Array.from(document.querySelectorAll(selectors)).filter(el => !el.hidden);
        if (!all.length) return;
        const thresholdY = window.innerHeight * 0.95;
        const above = all.filter(el => el.getBoundingClientRect().top <= thresholdY);
        const below = all.filter(el => el.getBoundingClientRect().top > thresholdY);

        if (above.length) {
            gsap.from(above, {
                y: options.aboveY ?? 14,
                opacity: 0,
                duration: options.duration ?? 0.48,
                stagger: options.stagger ?? 0.055,
                ease: "power2.out",
                clearProps: "transform,opacity"
            });
        }
        if (below.length) {
            gsap.set(below, { autoAlpha: 0, y: options.y ?? 24, scale: options.scale ?? 0.985 });
            ScrollTrigger.batch(below, {
                start: "top 92%",
                once: true,
                onEnter: batch => gsap.to(batch, {
                    autoAlpha: 1,
                    y: 0,
                    scale: 1,
                    duration: options.duration ?? 0.56,
                    stagger: options.stagger ?? 0.065,
                    ease: "power3.out",
                    overwrite: "auto",
                    clearProps: "transform,opacity,visibility"
                })
            });
        }
    }

    function initSectionAndCardReveals() {
        batchReveal(
            ".destination-grid > article, .landing-products > article, .reading-picks-grid > article, " +
            ".story-index > article, .editorial-grid > *, .tour-slot-grid > article, " +
            ".tour-book-slot-grid > button, .field-hub-grid > *, .destination-cluster-grid > *, " +
            ".season-phases-grid > *, .season-compare-grid > *, .season-guide-grid > *, " +
            ".specialty-season-cards > *, .specialty-gift-grid > *, .editorial-prep-grid > *, " +
            ".account-booking-list > .account-booking-card, .landing-explore-grid > *, " +
            ".destination-dossier-card, .specialty-dossier-card, " +
            ".heritage-stat-card, .festival-card, #danh-gia-tour article",
            { y: 26, scale: 0.982, stagger: 0.065, duration: 0.58 }
        );

        batchReveal(
            ".landing-section-heading, .specialty-section-header, .destination-results-heading, " +
            ".editorial-topic-heading, .tour-itinerary li, .season-timeline > *, " +
            ".landing-facts-grid > div, .destination-facts-grid > div, .specialty-facts-grid > div, " +
            ".season-facts-grid > div, .editorial-facts-grid > div, .account-stats > .account-stat, " +
            ".tour-route-map-shell, .tour-lock-banner, .share-bar",
            { y: 18, scale: 1, stagger: 0.05, duration: 0.48 }
        );

        batchReveal(
            ".landing-faq-list > details, .destination-faq-list > details, " +
            ".specialty-faq-list > details, .editorial-faq-list > details, " +
            ".booking-form-card, .booking-aside, .account-panel",
            { y: 16, scale: 1, stagger: 0.04, duration: 0.45 }
        );
    }

    function formatAnimatedCount(val, el) {
        const rounded = Math.round(val);
        const pad = parseInt(el.dataset.countPad || "0", 10);
        const fmt = el.dataset.countFormat || "";
        const suffix = el.dataset.countSuffix || "";
        let text;
        if (pad > 0) {
            text = String(rounded).padStart(pad, "0");
        } else if (fmt === "vi") {
            text = new Intl.NumberFormat("vi-VN").format(rounded);
        } else {
            text = String(rounded);
        }
        return text + suffix;
    }

    function initStatCountUps() {
        for (const el of document.querySelectorAll("[data-count-to]")) {
            const target = Number(el.dataset.countTo);
            if (!Number.isFinite(target) || target <= 0) continue;
            const counter = { value: 0 };
            ScrollTrigger.create({
                trigger: el,
                start: "top 92%",
                once: true,
                onEnter: () => {
                    gsap.to(counter, {
                        value: target,
                        duration: 1.05,
                        ease: "power2.out",
                        onUpdate: () => {
                            el.textContent = formatAnimatedCount(counter.value, el);
                        }
                    });
                }
            });
        }

        for (const numEl of document.querySelectorAll(".account-stat strong")) {
            const raw = numEl.textContent?.trim() || "";
            if (!/^[0-9]+$/.test(raw)) continue;
            const targetVal = Number(raw);
            if (targetVal <= 0) continue;
            const counter = { value: 0 };
            gsap.to(counter, {
                value: targetVal,
                duration: 0.75,
                ease: "power2.out",
                onUpdate: () => {
                    numEl.textContent = String(Math.round(counter.value));
                }
            });
        }
    }

    initProgressBar();
    initHeroEntrance();
    initCurtainReveals();
    initCoverParallax();
    initScrollTimelines();
    initSlidingTabs();
    initMagneticButtons();
    initSectionAndCardReveals();
    initStatCountUps();
})();
