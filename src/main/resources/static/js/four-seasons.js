(() => {
    for (const calendar of document.querySelectorAll('[data-four-seasons]')) {
        const tabs = Array.from(calendar.querySelectorAll('[data-season-tab]'));
        const panels = new Map(Array.from(calendar.querySelectorAll('[data-season-panel]'), panel => [panel.dataset.seasonPanel, panel]));
        const tabList = calendar.querySelector('.four-seasons-tabs');
        if (!tabList || !tabs.length || tabs.some(tab => !panels.has(tab.dataset.seasonTab))) continue;
        tabList.setAttribute('role', 'tablist');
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
                const entering = chosen && Boolean(active);
                panel.classList.toggle('is-entering', entering);
                if (entering) {
                    window.LucNganMotion?.animateSeasonPanel(panel);
                }
            }
            active = tab;
        }

        function choose(tab) {
            select(tab);
            // Preserve the chosen season on reload or return, without scrolling away from the tabs.
            if (tab.hash !== window.location.hash) {
                const url = new URL(window.location.href);
                url.hash = tab.hash;
                window.history.replaceState(window.history.state, '', url);
            }
        }

        for (const [index, tab] of tabs.entries()) {
            tab.setAttribute('role', 'tab');
            const panel = panels.get(tab.dataset.seasonTab);
            panel.setAttribute('role', 'tabpanel');
            panel.tabIndex = 0;
            tab.addEventListener('click', event => {
                if (event.defaultPrevented || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                choose(tab);
            });
            tab.addEventListener('keydown', event => {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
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
                choose(target);
            });
        }
        function linkedTab() {
            return tabs.find(tab => tab.hash === window.location.hash);
        }
        window.addEventListener('hashchange', () => {
            const tab = linkedTab();
            if (tab) select(tab);
        });
        select(linkedTab() || tabs.find(tab => tab.dataset.current === 'true') || tabs[0]);
    }
})();
