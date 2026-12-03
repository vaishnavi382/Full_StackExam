document.addEventListener('DOMContentLoaded', () => {
    const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    // Lightbox for gallery photos
    const lightbox = document.getElementById('photoLightbox');
    const lightboxImg = document.getElementById('lightboxImg');
    if (lightbox && lightboxImg) {
        document.querySelectorAll('.lightbox-trigger').forEach(img => {
            img.addEventListener('click', () => {
                lightboxImg.src = img.src;
                lightbox.classList.add('open');
            });
        });
        lightbox.addEventListener('click', () => {
            lightbox.classList.remove('open');
        });
    }

    // Subtle 3D tilt on desktop pointer movement (disabled for reduced-motion)
    const card = document.querySelector('.occasion-shell:not(#livePreviewShell) .occasion-card');
    if (card && !prefersReducedMotion && window.matchMedia('(pointer: fine)').matches) {
        card.addEventListener('mousemove', (e) => {
            const rect = card.getBoundingClientRect();
            const x = (e.clientX - rect.left) / rect.width - 0.5;
            const y = (e.clientY - rect.top) / rect.height - 0.5;
            card.style.transform = `rotateY(${x * 5}deg) rotateX(${-y * 5}deg)`;
        });
        card.addEventListener('mouseleave', () => {
            card.style.transform = 'rotateY(0deg) rotateX(0deg)';
        });
    }

    // Confetti animation for Birthday Celebration (skipped if prefers-reduced-motion)
    const canvas = document.getElementById('confettiCanvas');
    if (canvas && !prefersReducedMotion) {
        const ctx = canvas.getContext('2d');
        const colors = ['#ff5e7e', '#f59e0b', '#3b82f6', '#10b981', '#a855f7'];
        let pieces = [];

        function resize() {
            canvas.width = window.innerWidth;
            canvas.height = window.innerHeight;
        }
        resize();
        window.addEventListener('resize', resize);

        for (let i = 0; i < 65; i++) {
            pieces.push({
                x: Math.random() * canvas.width,
                y: Math.random() * canvas.height - canvas.height,
                w: 8 + Math.random() * 6,
                h: 5 + Math.random() * 5,
                vy: 1.4 + Math.random() * 2.2,
                vx: (Math.random() - 0.5) * 1.2,
                color: colors[i % colors.length],
                rot: Math.random() * Math.PI * 2
            });
        }

        function draw() {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
            pieces.forEach(p => {
                p.y += p.vy;
                p.x += p.vx;
                p.rot += 0.03;
                if (p.y > canvas.height) {
                    p.y = -15;
                    p.x = Math.random() * canvas.width;
                }
                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate(p.rot);
                ctx.fillStyle = p.color;
                ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
                ctx.restore();
            });
            requestAnimationFrame(draw);
        }
        requestAnimationFrame(draw);
    }
});
