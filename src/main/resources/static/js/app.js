
document.addEventListener("DOMContentLoaded", () => {
    // Filtro rapido de categorias en POS tactil
    const catSelect = document.getElementById("filtroCategoriaPos");
    if (catSelect) {
        catSelect.addEventListener("change", () => {
            const catId = catSelect.value;
            document.querySelectorAll("[data-categoria-id]").forEach(el => {
                el.style.display = (!catId || el.dataset.categoriaId === catId) ? "" : "none";
            });
        });
    }

    // Auto-actualizacion de pantalla de cocina cada 12 segundos
    const cocinaContainer = document.getElementById("cocina-board");
    if (cocinaContainer) {
        setTimeout(() => {
            window.location.reload();
        }, 12000);
    }
});