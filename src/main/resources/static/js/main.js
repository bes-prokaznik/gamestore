// Карусель фотографий на карточке товара
let carouselIndex = 0;
let carouselPhotos = [];

document.addEventListener('DOMContentLoaded', function () {
    const carousel = document.getElementById('carousel');
    if (!carousel) return;
    const raw = carousel.getAttribute('data-photos') || '';
    carouselPhotos = raw.split(',').map(s => s.trim()).filter(Boolean);
    updateCarousel();
});

function updateCarousel() {
    const img = document.getElementById('carousel-img');
    if (!img || carouselPhotos.length === 0) return;
    if (carouselIndex >= carouselPhotos.length) carouselIndex = 0;
    if (carouselIndex < 0) carouselIndex = carouselPhotos.length - 1;
    img.src = '/img/products/' + carouselPhotos[carouselIndex];
    document.querySelectorAll('#carousel .dot').forEach((dot, i) => {
        dot.classList.toggle('active', i === carouselIndex);
    });
}

function carouselNext() { carouselIndex++; updateCarousel(); }
function carouselPrev() { carouselIndex--; updateCarousel(); }
function carouselGo(dot) { carouselIndex = parseInt(dot.getAttribute('data-index'), 10); updateCarousel(); }
