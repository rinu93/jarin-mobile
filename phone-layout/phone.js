function (css) {
    const routes = {
        "https://jarin-dashboard.vercel.app": "team",
        "https://jarin-website.vercel.app": /^\/member(?:\.html)?\/?$/.test(location.pathname) ? "member" : "site"
    };
    const area = routes[location.origin];
    const root = document.documentElement;
    if (!area || root.dataset.jarinPhone) return;

    const style = document.createElement("style");
    style.textContent = css;
    document.head.append(style);
    root.dataset.jarinPhone = area;
    const phone = matchMedia("(max-width: 680px)");

    function publicPage() {
        const header = document.querySelector(".top-in");
        const launch = document.querySelector(".jc-launch");
        if (header && launch && !header.querySelector(".jarin-ask")) {
            const ask = document.createElement("button");
            ask.type = "button";
            ask.className = "jarin-ask";
            ask.textContent = "Ask JARIN";
            const panel = document.querySelector(".jc-panel");
            if (panel?.id) ask.setAttribute("aria-controls", panel.id);
            ask.addEventListener("click", () => launch.click());
            function syncChat() {
                const expanded = launch.getAttribute("aria-expanded");
                if (phone.matches && expanded === "false" && ask.getAttribute("aria-expanded") === "true") {
                    ask.focus({ preventScroll: true });
                }
                ask.setAttribute("aria-expanded", expanded ?? "false");
            }
            syncChat();
            new MutationObserver(syncChat).observe(launch, { attributes: true, attributeFilter: ["aria-expanded"] });
            header.append(ask);
            launch.classList.add("jarin-chat-proxied");
        }

        const trial = document.querySelector('.hero .cta a[href="#visit"]');
        if (trial && document.getElementById("trial")) trial.setAttribute("href", "#trial");
    }

    const fields = [
        ["Daily operations", "overview members attendance renewals enquiries clients me workouts"],
        ["Team & studio", "staff equipment hiring targets content themes offers"],
        ["Business tools", "finance build payroll approvals team recovery backup"]
    ];

    function teamMenu() {
        const menu = document.querySelector(".app.ab #nav");
        const linksToGroup = menu?.querySelectorAll(":scope > a[data-nav]:not(.jarin-menu-other)");
        if (!linksToGroup?.length) return;
        const pending = new Map([...linksToGroup].map(link => [link.hash.slice(1), link]));
        for (const [title, ids] of fields) {
            const links = ids.split(" ").map(id => pending.get(id)).filter(Boolean);
            if (!links.length) continue;
            const group = document.createElement("div");
            group.className = "jarin-section";
            const heading = document.createElement("h2");
            heading.textContent = title;
            group.append(heading, ...links);
            menu.append(group);
            for (const link of links) pending.delete(link.hash.slice(1));
        }
        for (const link of pending.values()) link.classList.add("jarin-menu-other");
    }

    function recordTables() {
        const tables = document.querySelectorAll(".mp .tbl-wrap > table, .app.ab #main .tbl-wrap > table");
        for (const table of tables) {
            if (table.dataset.jarinChecked) continue;
            table.dataset.jarinChecked = "true";
            const header = table.tHead;
            const body = table.tBodies[0];
            if (header?.rows.length !== 1 || table.tBodies.length !== 1 || !body?.rows.length || table.tFoot) continue;
            const labels = [...header.rows[0].cells].map(cell => cell.textContent.trim());
            if (labels.length < 2 || labels.length > 7 || labels.some(label => !label) || new Set(labels).size !== labels.length) continue;
            const rows = [...body.rows];
            if (rows.some(row => row.cells.length !== labels.length) || table.querySelector("[colspan], [rowspan], tbody th")) continue;

            table.setAttribute("role", "table");
            header.setAttribute("role", "rowgroup");
            body.setAttribute("role", "rowgroup");
            header.rows[0].setAttribute("role", "row");
            for (const cell of header.rows[0].cells) cell.setAttribute("role", "columnheader");
            for (const row of rows) {
                row.setAttribute("role", "row");
                [...row.cells].forEach((cell, index) => {
                    cell.setAttribute("role", "cell");
                    cell.dataset.jarinLabel = labels[index];
                });
            }
            table.classList.add("jarin-record-table");
        }
    }

    function labelMore(selector) {
        const button = document.querySelector(selector);
        const label = button?.querySelector("span");
        if (!label || label.dataset.jarinMore === "true") return;
        label.dataset.jarinMore = "true";
        const more = document.createElement("span");
        more.className = "jarin-more";
        more.textContent = "More";
        label.after(more);
    }

    function adapt() {
        if (area === "site") {
            if (phone.matches) publicPage();
            return;
        }
        if (area === "team") {
            teamMenu();
            labelMore('#dock [data-lens="open"]');
        } else {
            labelMore("#lensBtn");
        }
        recordTables();
    }

    let queued = false;
    function schedule() {
        if (queued) return;
        queued = true;
        requestAnimationFrame(() => {
            queued = false;
            adapt();
        });
    }
    adapt();
    phone.addEventListener("change", schedule);
    new MutationObserver(schedule).observe(document.body, { childList: true, subtree: true });
}
