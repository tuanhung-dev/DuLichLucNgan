document.addEventListener("submit", async event => {
    const form = event.target.closest("[data-admin-upload]");
    if (!form) return;

    const token = document.querySelector('meta[name="_csrf"]')?.content;
    const header = document.querySelector('meta[name="_csrf_header"]')?.content;
    if (!token || !header) return;

    event.preventDefault();
    const button = form.querySelector('button[type="submit"]');
    const feedback = form.querySelector("[data-upload-feedback]");
    if (button.disabled) return;
    button.disabled = true;
    feedback.textContent = "Đang lưu…";

    try {
        const response = await fetch(form.action, {
            method: "POST",
            headers: { [header]: token },
            body: new FormData(form),
            credentials: "same-origin"
        });
        const destination = new URL(response.url, window.location.href);
        if (destination.origin !== window.location.origin) {
            feedback.textContent = "Hãy tải lại trang quản trị rồi kiểm tra kết quả lưu.";
            return;
        }
        if (destination.pathname.endsWith("/admin/login")) {
            window.location.assign(destination.href);
            return;
        }
        if (!response.ok) {
            feedback.textContent = response.status === 413
                ? "Tệp ảnh vượt giới hạn dung lượng."
                : "Chưa lưu được. Hãy tải lại trang rồi thử lại.";
            return;
        }

        const nextDocument = new DOMParser().parseFromString(await response.text(), "text/html");
        const nextMain = nextDocument.querySelector("#admin-content");
        if (!nextMain) {
            window.location.assign(destination.href);
            return;
        }
        if (response.redirected && destination.href !== window.location.href) {
            window.history.replaceState(null, "", destination.href);
            window.scrollTo(0, 0);
        }
        document.title = nextDocument.title;
        document.querySelector("#admin-content").replaceWith(nextMain);
        nextMain.focus();
    } catch {
        feedback.textContent = "Kết nối bị gián đoạn. Kiểm tra dữ liệu đã lưu trước khi thử lại.";
    } finally {
        button.disabled = false;
    }
});
