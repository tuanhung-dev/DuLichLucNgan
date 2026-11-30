(() => {
    const bars = document.querySelectorAll("[data-share-bar]");
    if (!bars.length) return;

    for (const bar of bars) {
        const url = window.location.href;
        const title = bar.dataset.shareTitle || document.title;
        const copyBtn = bar.querySelector("[data-share-copy]");
        const fbLink = bar.querySelector("[data-share-facebook]");
        const zaloLink = bar.querySelector("[data-share-zalo]");
        const nativeBtn = bar.querySelector("[data-share-native]");
        const toast = bar.querySelector("[data-share-toast]");
        let timer = null;

        function showToast(msg) {
            if (!toast) return;
            toast.textContent = msg;
            toast.hidden = false;
            toast.classList.add("is-visible");
            clearTimeout(timer);
            timer = setTimeout(() => {
                toast.classList.remove("is-visible");
                toast.hidden = true;
            }, 2400);
        }

        if (fbLink) {
            fbLink.href = "https://www.facebook.com/sharer/sharer.php?u=" + encodeURIComponent(url);
        }
        if (zaloLink) {
            zaloLink.href = "https://sp.zalo.me/share_inline?url=" + encodeURIComponent(url);
        }

        if (copyBtn) {
            copyBtn.addEventListener("click", async () => {
                try {
                    if (navigator.clipboard && window.isSecureContext) {
                        await navigator.clipboard.writeText(url);
                    } else {
                        const tmp = document.createElement("input");
                        tmp.value = url;
                        document.body.appendChild(tmp);
                        tmp.select();
                        document.execCommand("copy");
                        tmp.remove();
                    }
                    showToast("Đã sao chép đường dẫn để chia sẻ!");
                } catch (err) {
                    showToast("Không sao chép tự động được, hãy copy trên thanh địa chỉ.");
                }
            });
        }

        if (nativeBtn && typeof navigator.share === "function") {
            nativeBtn.hidden = false;
            nativeBtn.addEventListener("click", async () => {
                try {
                    await navigator.share({ title, url });
                } catch (ignored) {
                    // User dismissed share sheet.
                }
            });
        }
    }
})();
