document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('qrModal');
    if (!modal) return;

    const modalImg = document.getElementById('qrModalImg');
    const modalTitle = document.getElementById('qrModalTitle');
    const modalUrl = document.getElementById('qrModalUrl');
    const downloadLink = document.getElementById('qrDownloadLink');
    const copyBtn = document.getElementById('copyUrlBtn');
    const closeBtn = document.getElementById('closeQrModalBtn');

    function openQrModal(pageId, title, url) {
        modalTitle.textContent = title || 'Share Occasion Page';
        modalImg.src = '/api/qr/' + pageId + '?t=' + Date.now();
        modalUrl.value = url;
        downloadLink.href = '/qr/' + pageId + '/download';
        modal.classList.add('open');
    }

    document.querySelectorAll('.qr-open-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            openQrModal(btn.dataset.pageId, btn.dataset.title, btn.dataset.url);
        });
    });

    closeBtn.addEventListener('click', () => modal.classList.remove('open'));
    modal.addEventListener('click', (e) => {
        if (e.target === modal) modal.classList.remove('open');
    });

    copyBtn.addEventListener('click', async () => {
        try {
            await navigator.clipboard.writeText(modalUrl.value);
            copyBtn.textContent = 'Copied!';
            setTimeout(() => { copyBtn.textContent = 'Copy'; }, 1600);
        } catch {
            modalUrl.select();
            document.execCommand('copy');
        }
    });

    const autoOpenId = modal.dataset.autoOpenId;
    if (autoOpenId) {
        const matchingBtn = document.querySelector('.qr-open-btn[data-page-id="' + autoOpenId + '"]');
        if (matchingBtn) {
            openQrModal(matchingBtn.dataset.pageId, matchingBtn.dataset.title, matchingBtn.dataset.url);
        }
    }
});
