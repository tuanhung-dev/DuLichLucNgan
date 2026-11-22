document.addEventListener("submit", async event => {
    const form = event.target.closest("[data-season-upload]");
    if (!form) return;

    const token = document.querySelector('meta[name="_csrf"]')?.content;
    const header = document.querySelector('meta[name="_csrf_header"]')?.content;
    if (!token || !header) return;

    event.preventDefault();
    const submit = form.querySelector('button[type="submit"]');
    const feedback = form.querySelector("[data-upload-feedback]");
    submit.disabled = true;
    feedback.textContent = "Đang tải ảnh…";

    try {
        const response = await fetch(form.action, {
            method: "POST",
            headers: { [header]: token },
            body: new FormData(form),
            credentials: "same-origin"
        });
        if (response.redirected && response.url !== window.location.href) {
            window.location.assign(response.url);
            return;
        }
        if (!response.ok) {
            feedback.textContent = response.status === 413
                ? "Tệp ảnh vượt giới hạn dung lượng."
                : "Chưa tải được ảnh. Hãy tải lại trang rồi thử lại.";
            return;
        }

        const nextDocument = new DOMParser().parseFromString(await response.text(), "text/html");
        const nextMain = nextDocument.querySelector("#admin-content");
        if (nextMain) {
            document.querySelector("#admin-content").replaceWith(nextMain);
            nextMain.focus();
        } else {
            feedback.textContent = "Tải lại trang để kiểm tra danh sách ảnh.";
        }
    } catch {
        feedback.textContent = "Kết nối bị gián đoạn. Kiểm tra thư viện trước khi tải lại ảnh.";
    } finally {
        submit.disabled = false;
    }
});
