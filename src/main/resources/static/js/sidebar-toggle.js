// ============================================================
// sidebar-toggle.js
// Controla el desplegado/colapso de la sidebar en escritorio
// y el panel deslizable (off-canvas) en mobile.
// ============================================================
(function () {
    const sidebar = document.getElementById('sitraSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    const toggleBtn = document.getElementById('sidebarToggle');
    const main = document.querySelector('.sitra-main');

    if (!sidebar || !toggleBtn) return;

    const STORAGE_KEY = 'sitra-sidebar-collapsed';
    const MOBILE_BREAKPOINT = 991;
    const esMobile = () => window.innerWidth <= MOBILE_BREAKPOINT;

    function abrirEnMobile() {
        sidebar.classList.add('sitra-sidebar--mobile-open');
        overlay?.classList.add('sidebar-overlay--visible');
        toggleBtn.setAttribute('aria-expanded', 'true');
    }

    function cerrarEnMobile() {
        sidebar.classList.remove('sitra-sidebar--mobile-open');
        overlay?.classList.remove('sidebar-overlay--visible');
        toggleBtn.setAttribute('aria-expanded', 'false');
    }

    function alternarEscritorio() {
        const colapsada = sidebar.classList.toggle('sitra-sidebar--collapsed');
        main?.classList.toggle('sitra-main--collapsed', colapsada);
        toggleBtn.setAttribute('aria-expanded', String(!colapsada));
        localStorage.setItem(STORAGE_KEY, String(colapsada));
    }

    function alternarSidebar() {
        if (esMobile()) {
            const abierta = sidebar.classList.contains('sitra-sidebar--mobile-open');
            abierta ? cerrarEnMobile() : abrirEnMobile();
        } else {
            alternarEscritorio();
        }
    }

    function restaurarEstadoGuardado() {
        if (esMobile()) return;
        const colapsada = true;
        if (colapsada) {
            sidebar.classList.add('sitra-sidebar--collapsed');
            main?.classList.add('sitra-main--collapsed');
            toggleBtn.setAttribute('aria-expanded', 'false');
        }
    }

    // Click en el botón hamburguesa
    toggleBtn.addEventListener('click', alternarSidebar);

    // Click en el overlay: cierra la sidebar en mobile
    overlay?.addEventListener('click', cerrarEnMobile);

    // Al navegar (click en un link) se cierra el panel en mobile
    sidebar.querySelectorAll('.sidebar__link').forEach(function (link) {
        link.addEventListener('click', function () {
            if (esMobile()) cerrarEnMobile();
        });
    });

    // Cerrar con la tecla Escape en mobile
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && esMobile()) cerrarEnMobile();
    });

    // Al redimensionar la ventana, limpiar estados que no correspondan
    window.addEventListener('resize', function () {
        if (!esMobile()) cerrarEnMobile();
    });

    restaurarEstadoGuardado();
})();