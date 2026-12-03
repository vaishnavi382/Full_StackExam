document.addEventListener('DOMContentLoaded', () => {
    const stepPills = document.querySelectorAll('.step-pill');
    const stepPanels = document.querySelectorAll('.wizard-step');
    const MAX_FILE_SIZE = 5 * 1024 * 1024;
    const ALLOWED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];

    const LABELS = {
        EN: {
            BIRTHDAY: { badge: 'Happy Birthday', forLabel: 'Dedicated To', fromLabel: 'With Love From' },
            ANNIVERSARY: { badge: 'Happy Anniversary', forLabel: 'Dedicated To', fromLabel: 'With Love From' }
        },
        HI: {
            BIRTHDAY: { badge: 'जन्मदिन की शुभकामनाएँ', forLabel: 'प्रिय', fromLabel: 'सप्रेम भेंट' },
            ANNIVERSARY: { badge: 'वर्षगांठ की शुभकामनाएँ', forLabel: 'प्रिय', fromLabel: 'सप्रेम भेंट' }
        },
        HINGLISH: {
            BIRTHDAY: { badge: 'Janamdin Mubarak', forLabel: 'Dil Se For', fromLabel: 'Pyar Se' },
            ANNIVERSARY: { badge: 'Happy Anniversary Celebration', forLabel: 'Dil Se For', fromLabel: 'Pyar Se' }
        }
    };

    function goToStep(stepNumber) {
        stepPanels.forEach(panel => {
            panel.classList.toggle('active', panel.dataset.step === String(stepNumber));
        });
        stepPills.forEach(pill => {
            const pillStep = Number(pill.dataset.step);
            pill.classList.toggle('active', pillStep === Number(stepNumber));
            pill.classList.toggle('completed', pillStep < Number(stepNumber));
        });
    }

    stepPills.forEach(pill => {
        pill.addEventListener('click', () => goToStep(pill.dataset.step));
    });

    document.querySelectorAll('.next-step-btn').forEach(btn => {
        btn.addEventListener('click', () => goToStep(btn.dataset.next));
    });

    document.querySelectorAll('.prev-step-btn').forEach(btn => {
        btn.addEventListener('click', () => goToStep(btn.dataset.prev));
    });

    function refreshChoiceCards() {
        document.querySelectorAll('.choice-card').forEach(card => {
            const radio = card.querySelector('input[type="radio"]');
            if (radio) {
                card.classList.toggle('selected', radio.checked);
            }
        });
    }

    // Live Preview Updater
    const liveShell = document.getElementById('livePreviewShell');
    const previewThemeLabel = document.getElementById('previewThemeLabel');
    const previewFloral = document.getElementById('previewFloral');
    const previewBadge = document.getElementById('previewBadge');
    const previewTitle = document.getElementById('previewTitle');
    const previewRecipient = document.getElementById('previewRecipient');
    const previewMessage = document.getElementById('previewMessage');
    const previewSender = document.getElementById('previewSender');
    const previewGallery = document.getElementById('previewGallery');

    // Accumulate multiple selected files across one or multiple selections
    const selectedFilesTransfer = new DataTransfer();
    let newPreviewUrls = [];

    function updateLivePreview() {
        refreshChoiceCards();

        const occasionType = document.querySelector('input[name="occasionType"]:checked')?.value || 'BIRTHDAY';
        const language = document.getElementById('languageSelect')?.value || 'EN';
        const recipient = document.getElementById('recipientName')?.value.trim() || 'Recipient';
        const sender = document.getElementById('senderName')?.value.trim() || 'Sender';
        const title = document.getElementById('pageTitle')?.value.trim() || 'Your Celebration Title';
        const message = document.getElementById('personalMessage')?.value.trim()
            || 'Your heartfelt message will appear right here as you type...';

        const langPack = (LABELS[language] && LABELS[language][occasionType]) || LABELS.EN.BIRTHDAY;
        previewBadge.textContent = langPack.badge;
        previewTitle.textContent = title;
        previewRecipient.textContent = langPack.forLabel + ': ' + recipient;
        previewMessage.textContent = message;
        previewSender.textContent = langPack.fromLabel + ': ' + sender;

        const selectedTemplate = document.querySelector('input[name="templateId"]:checked');
        if (selectedTemplate) {
            const themeClass = selectedTemplate.dataset.themeClass || 'theme-birthday-celebration';
            const templateName = selectedTemplate.closest('.template-choice')?.querySelector('strong')?.textContent || '';
            liveShell.className = 'occasion-shell ' + themeClass;
            previewThemeLabel.textContent = templateName;
            previewFloral.style.display = themeClass === 'theme-romantic-anniversary' ? 'block' : 'none';
        }

        // Render ALL existing saved images + ALL newly selected images in Live Preview
        previewGallery.innerHTML = '';
        document.querySelectorAll('#existingMediaGrid img').forEach(img => {
            const div = document.createElement('div');
            div.className = 'gallery-photo';
            const previewImg = document.createElement('img');
            previewImg.src = img.src;
            previewImg.alt = 'Saved photo';
            div.appendChild(previewImg);
            previewGallery.appendChild(div);
        });
        newPreviewUrls.forEach(url => {
            const div = document.createElement('div');
            div.className = 'gallery-photo';
            const previewImg = document.createElement('img');
            previewImg.src = url;
            previewImg.alt = 'New photo';
            div.appendChild(previewImg);
            previewGallery.appendChild(div);
        });
    }

    document.querySelectorAll('.live-input').forEach(el => {
        el.addEventListener('input', updateLivePreview);
        el.addEventListener('change', updateLivePreview);
    });

    const dropzone = document.getElementById('imageDropzone');
    const imagesInput = document.getElementById('imagesInput');
    const newThumbsContainer = document.getElementById('newThumbsContainer');
    const uploadErrorBox = document.getElementById('uploadErrorBox');

    function rebuildNewThumbnails() {
        newThumbsContainer.innerHTML = '';
        newPreviewUrls.forEach(u => URL.revokeObjectURL(u));
        newPreviewUrls = [];

        Array.from(selectedFilesTransfer.files).forEach((file, index) => {
            const objectUrl = URL.createObjectURL(file);
            newPreviewUrls.push(objectUrl);

            const thumb = document.createElement('div');
            thumb.className = 'thumb-item';

            const img = document.createElement('img');
            img.src = objectUrl;
            img.alt = file.name;

            const removeBtn = document.createElement('button');
            removeBtn.type = 'button';
            removeBtn.className = 'thumb-remove';
            removeBtn.title = 'Remove photo';
            removeBtn.innerHTML = '&times;';
            removeBtn.addEventListener('click', () => {
                removeSelectedFileAt(index);
            });

            thumb.appendChild(img);
            thumb.appendChild(removeBtn);
            newThumbsContainer.appendChild(thumb);
        });

        imagesInput.files = selectedFilesTransfer.files;
        updateLivePreview();
    }

    function removeSelectedFileAt(removeIndex) {
        const updated = new DataTransfer();
        Array.from(selectedFilesTransfer.files).forEach((file, idx) => {
            if (idx !== removeIndex) {
                updated.items.add(file);
            }
        });
        selectedFilesTransfer.items.clear();
        Array.from(updated.files).forEach(file => selectedFilesTransfer.items.add(file));
        rebuildNewThumbnails();
    }

    function addFiles(fileList) {
        uploadErrorBox.style.display = 'none';
        uploadErrorBox.textContent = '';

        const errors = [];
        Array.from(fileList).forEach(file => {
            const ext = file.name.toLowerCase().split('.').pop();
            const validExt = ['jpg', 'jpeg', 'png', 'webp'].includes(ext);
            const validType = ALLOWED_TYPES.includes(file.type.toLowerCase()) || (file.type === '' && validExt);

            if (!validType || !validExt) {
                errors.push(file.name + ': Only JPG, JPEG, PNG, and WebP are allowed.');
                return;
            }
            if (file.size > MAX_FILE_SIZE) {
                errors.push(file.name + ': Exceeds 5 MB maximum size.');
                return;
            }
            selectedFilesTransfer.items.add(file);
        });

        if (errors.length > 0) {
            uploadErrorBox.textContent = errors.join(' ');
            uploadErrorBox.style.display = 'block';
        }
        rebuildNewThumbnails();
    }

    if (dropzone && imagesInput) {
        dropzone.addEventListener('click', () => imagesInput.click());

        dropzone.addEventListener('dragover', (e) => {
            e.preventDefault();
            dropzone.style.borderColor = 'var(--primary)';
        });

        dropzone.addEventListener('dragleave', () => {
            dropzone.style.borderColor = '#cbd5e1';
        });

        dropzone.addEventListener('drop', (e) => {
            e.preventDefault();
            dropzone.style.borderColor = '#cbd5e1';
            if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
                addFiles(e.dataTransfer.files);
            }
        });

        imagesInput.addEventListener('change', () => {
            if (imagesInput.files && imagesInput.files.length > 0) {
                addFiles(imagesInput.files);
            }
        });
    }

    // Delete existing saved media in edit mode
    document.querySelectorAll('.existing-media-remove').forEach(btn => {
        btn.addEventListener('click', async () => {
            const mediaId = btn.dataset.mediaId;
            if (!confirm('Remove this saved photo?')) return;

            const csrfInput = document.querySelector('#wizardForm input[name="_csrf"]');
            const headers = csrfInput ? { 'X-CSRF-TOKEN': csrfInput.value } : {};

            const res = await fetch('/api/media/' + mediaId, {
                method: 'DELETE',
                headers
            });
            if (res.ok) {
                const card = document.getElementById('media-card-' + mediaId);
                if (card) card.remove();
                updateLivePreview();
            } else {
                alert('Failed to remove photo.');
            }
        });
    });

    updateLivePreview();
});
