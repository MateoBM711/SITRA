/**
 * Confirmación de borrado (baja lógica) mediante modal.
 * Requiere que la vista incluya el fragmento fragments/confirmModal :: modalConfirmarBorrado.
 *
 * Uso en el <form> de borrado:
 *   <form onsubmit="return confirmarBorrado(event, this)"> ... </form>
 */
(function () {
    let formPendiente = null;

    function obtenerNombreFila(form) {
        const fila = form.closest('tr');
        if (!fila) return 'este registro';
        const candidato = fila.querySelector('.cell-primary, .cell-razonSocial');
        return candidato?.textContent?.trim() || 'este registro';
    }

    // Expuesta globalmente: se llama desde el atributo onsubmit del form
    window.confirmarBorrado = function (event, form) {
        event.preventDefault();

        const modal = document.getElementById('modalConfirmarBorrado');
        if (!modal) {
            // Fallback por si la vista no incluyó el fragmento del modal
            console.warn('modalConfirmarBorrado no encontrado en el DOM');
            return false;
        }

        formPendiente = form;
        document.getElementById('modalBorradoNombre').textContent = obtenerNombreFila(form);
        modal.hidden = false;
        document.getElementById('modalBorradoConfirmar').focus();

        return false;
    };

    document.addEventListener('DOMContentLoaded', function () {
        const modal = document.getElementById('modalConfirmarBorrado');
        if (!modal) return; // la página no usa el modal de borrado

        const btnCancelar = document.getElementById('modalBorradoCancelar');
        const btnConfirmar = document.getElementById('modalBorradoConfirmar');

        function cerrarModal() {
            modal.hidden = true;
            formPendiente = null;
        }

        btnCancelar.addEventListener('click', cerrarModal);

        btnConfirmar.addEventListener('click', function () {
            if (formPendiente) formPendiente.submit();
            cerrarModal();
        });

        modal.addEventListener('click', function (e) {
            if (e.target === modal) cerrarModal();
        });

        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && !modal.hidden) cerrarModal();
        });
    });
})();