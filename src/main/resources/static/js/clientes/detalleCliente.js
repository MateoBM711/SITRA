document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modal-overlay');
    const form = document.getElementById('form-movimiento');
    const amountInput = document.getElementById('monto-movimiento');
    const amountHelp = document.getElementById('ayuda-monto');
    const invoiceData = document.getElementById('datos-factura');
    const invoiceType = document.getElementById('tipo-factura');
    const invoiceNumber = document.getElementById('numero-factura');
    const principalBalance = document.getElementById('saldo-principal');
    const detailBalance = document.getElementById('saldo-detalle');
    const historyBody = document.getElementById('historial-movimientos-body');
    const radios = document.querySelectorAll('input[name="tipoMovimiento"]');
    const modalTitle = document.getElementById('modal-titulo');
    const submitButton = document.getElementById('guardar-movimiento');
    const deleteModal = document.getElementById('modalConfirmarBorrado');
    const deleteModalName = document.getElementById('modalBorradoNombre');
    const deleteModalConfirm = document.getElementById('modalBorradoConfirmar');
    let editingMovementId = null;
    let pendingDeletionId = null;

    // El saldo se obtiene siempre del texto visible; 450230.00 es el respaldo inicial solicitado.
    const parsedBalance = parseCurrency(principalBalance.textContent);
    let currentBalance = Number.isFinite(parsedBalance) ? parsedBalance : 450230.00;

    function parseCurrency(value) {
        const normalized = value.replace(/[^\d,-]/g, '').replace(/\./g, '').replace(',', '.');
        return Number.parseFloat(normalized);
    }

    function formatCurrency(value) {
        const formattedValue = Math.abs(value).toLocaleString('es-AR', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
        return `${value < 0 ? '-$ ' : '$ '}${formattedValue}`;
    }

    function updateBalanceAppearance() {
        [principalBalance, detailBalance].forEach((balanceElement) => {
            balanceElement.classList.toggle('saldo-valor--a-favor', currentBalance < 0);
            balanceElement.classList.toggle('saldo-valor--deudor', currentBalance > 0);
        });
    }

    function selectedType() {
        return document.querySelector('input[name="tipoMovimiento"]:checked').value;
    }

    function invoicePrefix() {
        return '00002-';
    }

    function formatInvoiceNumber(value) {
        const digits = value.replace(/\D/g, '');
        const hasInvoicePrefix = /^0000\d-/.test(value);
        const suffix = hasInvoicePrefix ? digits.slice(5, 13) : digits.slice(-8);
        return `${invoicePrefix()}${suffix}`;
    }

    function updateAmountField() {
        const isTotalPayment = selectedType() === 'cobro-total';
        const isInvoice = selectedType() === 'factura-venta';
        amountInput.disabled = isTotalPayment && editingMovementId === null;
        amountInput.required = !isTotalPayment || editingMovementId !== null;
        if (isTotalPayment && editingMovementId === null) amountInput.value = formatCurrency(Math.abs(currentBalance));
        invoiceData.classList.toggle('hidden', !isInvoice);
        invoiceData.setAttribute('aria-hidden', String(!isInvoice));
        if (isInvoice && !invoiceNumber.value) invoiceNumber.value = invoicePrefix();
        amountHelp.textContent = isTotalPayment
            ? `Se cancelará la deuda actual de ${formatCurrency(currentBalance)}.`
            : selectedType() === 'factura-venta'
                ? 'El importe aumentará la deuda del cliente.'
                : 'El importe reducirá la deuda del cliente.';
    }

    function resetForm() {
        editingMovementId = null;
        form.reset();
        amountInput.disabled = false;
        amountInput.required = true;
        updateAmountField();
    }

    function closeModal() {
        modal.classList.add('hidden');
        resetForm();
    }

    async function deleteMovement(movementId) {
        try {
            const response = await fetch(`/clientes/detalle/${encodeURIComponent(form.dataset.clienteId)}/movimientos/${encodeURIComponent(movementId)}`, {
                method: 'DELETE'
            });
            if (!response.ok) throw new Error('No se pudo eliminar el movimiento.');
            window.location.reload();
        } catch (error) {
            window.alert('No se pudo eliminar el movimiento. Intentá nuevamente.');
        }
    }

    function openModal() {
        modalTitle.textContent = 'Registrar movimiento';
        submitButton.textContent = 'Registrar';
        modal.classList.remove('hidden');
        updateAmountField();
        window.setTimeout(() => amountInput.focus(), 0);
    }

    document.getElementById('abrir-modal-saldo').addEventListener('click', openModal);
    document.getElementById('cancelar-modal').addEventListener('click', closeModal);
    document.getElementById('cerrar-modal').addEventListener('click', closeModal);
    radios.forEach((radio) => radio.addEventListener('change', updateAmountField));
    historyBody.addEventListener('click', async (event) => {
        const action = event.target.closest('.movimiento-accion');
        if (!action) return;

        const row = action.closest('tr');
        const movementId = row.dataset.movimientoId;
        if (action.classList.contains('movimiento-accion--editar')) {
            editingMovementId = movementId;
            const type = row.dataset.tipo;
            document.querySelector(`input[name="tipoMovimiento"][value="${type}"]`).checked = true;
            amountInput.value = formatCurrency(Number(row.dataset.monto));
            const invoiceMatch = row.dataset.comprobante.match(/^([ABC])-(.+)$/);
            invoiceType.value = invoiceMatch ? invoiceMatch[1] : 'A';
            invoiceNumber.value = invoiceMatch ? formatInvoiceNumber(invoiceMatch[2]) : '';
            modalTitle.textContent = 'Editar movimiento';
            submitButton.textContent = 'Guardar cambios';
            modal.classList.remove('hidden');
            updateAmountField();
            return;
        }

        pendingDeletionId = movementId;
        deleteModalName.textContent = 'este movimiento';
        deleteModal.hidden = false;
        deleteModalConfirm.focus();
    });

    deleteModalConfirm.addEventListener('click', () => {
        if (pendingDeletionId === null) return;
        const movementId = pendingDeletionId;
        pendingDeletionId = null;
        deleteMovement(movementId);
    });

    amountInput.addEventListener('input', () => {
        // Máscara monetaria: los dígitos ingresados representan centavos.
        // Ej.: $ 100,00 + "0" se transforma en $ 1.000,00.
        const cents = amountInput.value.replace(/\D/g, '');
        amountInput.value = cents ? formatCurrency(Number(cents) / 100) : '';
        amountInput.setCustomValidity('');
    });

    invoiceNumber.addEventListener('input', () => {
        invoiceNumber.value = formatInvoiceNumber(invoiceNumber.value);
    });

    modal.addEventListener('click', (event) => {
        if (event.target === modal) closeModal();
    });

    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && !modal.classList.contains('hidden')) closeModal();
    });

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const type = selectedType();
        const amount = type === 'cobro-total' && editingMovementId === null ? currentBalance : parseCurrency(amountInput.value);

        if (!Number.isFinite(amount) || amount <= 0) {
            amountInput.setCustomValidity('Ingresá un monto válido, por ejemplo: $ 1.250,00.');
            form.reportValidity();
            amountInput.focus();
            return;
        }

        try {
            const endpoint = editingMovementId === null
                ? `/clientes/detalle/${encodeURIComponent(form.dataset.clienteId)}/movimientos`
                : `/clientes/detalle/${encodeURIComponent(form.dataset.clienteId)}/movimientos/${encodeURIComponent(editingMovementId)}`;
            const response = await fetch(endpoint, {
                method: editingMovementId === null ? 'POST' : 'PUT',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: new URLSearchParams({
                    tipo: type,
                    monto: String(amount),
                    tipoFactura: invoiceType.value,
                    numeroFactura: invoiceNumber.value
                })
            });

            if (!response.ok) throw new Error('No se pudo guardar el movimiento.');

            if (editingMovementId !== null) {
                window.location.reload();
                return;
            }

            const movimiento = await response.json();
            currentBalance = Number(movimiento.saldoActual);
            principalBalance.textContent = formatCurrency(currentBalance);
            detailBalance.textContent = formatCurrency(currentBalance);
            updateBalanceAppearance();

            document.getElementById('historial-vacio')?.remove();
            const row = document.createElement('tr');
            row.dataset.movimientoId = movimiento.id;
            row.dataset.tipo = movimiento.tipoCodigo;
            row.dataset.monto = movimiento.montoValor;
            row.dataset.comprobante = movimiento.comprobante;
            row.innerHTML = `
                <td>${movimiento.fecha}</td>
                <td><span class="movimiento-tipo ${movimiento.tipoClase}">${movimiento.tipo}</span></td>
                <td>${movimiento.comprobante}</td>
                <td class="${movimiento.montoClase}">${movimiento.monto}</td>
                <td>${movimiento.saldo}</td>
                <td><div class="movimiento-acciones"><button type="button" class="movimiento-accion movimiento-accion--editar" title="Editar movimiento"><svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg><span class="sr-only">Editar</span></button><button type="button" class="movimiento-accion movimiento-accion--eliminar" title="Eliminar movimiento"><svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg><span class="sr-only">Eliminar</span></button></div></td>`;
            historyBody.prepend(row);
            closeModal();
        } catch (error) {
            amountInput.setCustomValidity('No se pudo guardar el movimiento. Intentá nuevamente.');
            form.reportValidity();
            amountInput.focus();
        }
    });
});
