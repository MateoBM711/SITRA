document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modal-overlay');
    const form = document.getElementById('form-movimiento');
    const amountInput = document.getElementById('monto-movimiento');
    const amountHelp = document.getElementById('ayuda-monto');
    const clientDebt = document.getElementById('deuda-cliente-movimiento');
    const invoiceData = document.getElementById('datos-factura');
    const invoiceType = document.getElementById('tipo-factura');
    const invoiceNumber = document.getElementById('numero-factura');
    const principalBalance = document.getElementById('saldo-principal');
    const detailBalance = document.getElementById('saldo-detalle');
    const historyBody = document.getElementById('historial-movimientos-body');
    const radios = document.querySelectorAll('input[name="tipoMovimiento"]');
    const paymentData = document.getElementById('datos-pago-cliente');
    const paymentTypes = document.querySelectorAll('input[name="formaPagoCliente"]');
    const bankContainer = document.getElementById('banco-pago-cliente-contenedor');
    const bankInput = document.getElementById('banco-pago-cliente');
    const checkContainer = document.getElementById('cheque-pago-cliente-contenedor');
    const checkInput = document.getElementById('cheque-pago-cliente');
    const newCheckModal = document.getElementById('modal-nuevo-cheque');
    const newCheckForm = document.getElementById('form-nuevo-cheque');
    const newCheckNumber = document.getElementById('nuevo-cheque-numero');
    const newCheckAmount = document.getElementById('nuevo-cheque-importe');
    const newCheckIssueDate = document.getElementById('nuevo-cheque-emision');
    const newCheckDueDate = document.getElementById('nuevo-cheque-vencimiento');
    const newCheckHelp = document.getElementById('ayuda-nuevo-cheque');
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

    function updateClientDebt() {
        clientDebt.textContent = formatCurrency(Math.max(currentBalance, 0));
    }

    function selectedType() {
        return document.querySelector('input[name="tipoMovimiento"]:checked').value;
    }

    function selectedPaymentMethod() {
        return document.querySelector('input[name="formaPagoCliente"]:checked').value;
    }

    function formatInvoiceNumber(value) {
        const digits = value.replace(/\D/g, '');
        const pointOfSale = digits.slice(0, 5);
        const number = digits.slice(5, 13);
        return number ? `${pointOfSale}-${number}` : pointOfSale;
    }

    function updateAmountField() {
        const isTotalPayment = selectedType() === 'cobro-total';
        amountInput.disabled = isTotalPayment && editingMovementId === null;
        amountInput.required = !isTotalPayment || editingMovementId !== null;
        if (isTotalPayment && editingMovementId === null) amountInput.value = formatCurrency(Math.abs(currentBalance));
        invoiceData.classList.remove('hidden');
        invoiceData.setAttribute('aria-hidden', 'false');
        paymentData.hidden = selectedType() === 'factura-venta';
        updatePaymentMethodFields();
        amountHelp.textContent = isTotalPayment
            ? `Se cancelará la deuda actual de ${formatCurrency(currentBalance)}.`
            : selectedType() === 'factura-venta'
                ? 'El importe aumentará la deuda del cliente.'
                : 'El importe reducirá la deuda del cliente.';
    }

    function updatePaymentMethodFields() {
        const isPayment = !paymentData.hidden;
        const method = selectedPaymentMethod();
        const showBank = isPayment && method === 'transferencia';
        const showCheck = isPayment && method === 'cheque';

        bankContainer.hidden = !showBank;
        bankInput.disabled = !showBank;
        bankInput.required = showBank;
        checkContainer.hidden = !showCheck;
        checkInput.disabled = !showCheck;
        checkInput.required = showCheck;
    }

    function cargarMontoDelCheque() {
        const importe = Number(checkInput.selectedOptions[0]?.dataset.importe);
        if (Number.isFinite(importe)) {
            amountInput.value = formatCurrency(importe);
            amountInput.setCustomValidity('');
        }
    }

    function todayIso() {
        const today = new Date();
        const offset = today.getTimezoneOffset();
        return new Date(today.getTime() - offset * 60000).toISOString().slice(0, 10);
    }

    function closeNewCheckModal() {
        newCheckModal.classList.add('hidden');
    }

    function openNewCheckModal() {
        newCheckForm.reset();
        const today = todayIso();
        newCheckIssueDate.value = today;
        newCheckDueDate.value = today;
        newCheckDueDate.min = today;
        newCheckHelp.textContent = 'El cheque se registrará como disponible.';
        newCheckModal.classList.remove('hidden');
        window.setTimeout(() => newCheckNumber.focus(), 0);
    }

    function resetForm() {
        editingMovementId = null;
        form.reset();
        amountInput.disabled = false;
        amountInput.required = true;
        document.querySelector('input[name="formaPagoCliente"][value="efectivo"]').checked = true;
        bankInput.value = '';
        checkInput.value = '';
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
        updateClientDebt();
        modal.classList.remove('hidden');
        updateAmountField();
        window.setTimeout(() => amountInput.focus(), 0);
    }

    document.getElementById('abrir-modal-saldo').addEventListener('click', openModal);
    document.getElementById('cancelar-modal').addEventListener('click', closeModal);
    document.getElementById('cerrar-modal').addEventListener('click', closeModal);
    document.getElementById('abrir-modal-nuevo-cheque').addEventListener('click', openNewCheckModal);
    document.getElementById('cerrar-modal-nuevo-cheque').addEventListener('click', closeNewCheckModal);
    document.getElementById('cancelar-modal-nuevo-cheque').addEventListener('click', closeNewCheckModal);
    radios.forEach((radio) => radio.addEventListener('change', updateAmountField));
    paymentTypes.forEach((input) => input.addEventListener('change', updatePaymentMethodFields));
    checkInput.addEventListener('change', cargarMontoDelCheque);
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
            const paymentMethod = row.dataset.formaPago || 'efectivo';
            document.querySelector(`input[name="formaPagoCliente"][value="${paymentMethod}"]`).checked = true;
            bankInput.value = row.dataset.bancoPago || '';
            if (paymentMethod === 'cheque' && row.dataset.chequeId && !checkInput.querySelector(`option[value="${row.dataset.chequeId}"]`)) {
                checkInput.add(new Option('Cheque registrado', row.dataset.chequeId, false, false));
            }
            checkInput.value = row.dataset.chequeId || '';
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
        if (event.key !== 'Escape') return;
        if (!newCheckModal.classList.contains('hidden')) {
            closeNewCheckModal();
        } else if (!modal.classList.contains('hidden')) {
            closeModal();
        }
    });

    newCheckModal.addEventListener('click', (event) => {
        if (event.target === newCheckModal) closeNewCheckModal();
    });

    newCheckNumber.addEventListener('input', () => {
        newCheckNumber.value = newCheckNumber.value.replace(/\D/g, '');
        newCheckNumber.setCustomValidity('');
    });

    newCheckAmount.addEventListener('input', () => {
        const cents = newCheckAmount.value.replace(/\D/g, '');
        newCheckAmount.value = cents ? formatCurrency(Number(cents) / 100) : '';
        newCheckAmount.setCustomValidity('');
    });

    newCheckForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const amount = parseCurrency(newCheckAmount.value);
        if (!Number.isFinite(amount) || amount <= 0) {
            newCheckAmount.setCustomValidity('Ingresá un importe válido.');
            newCheckForm.reportValidity();
            newCheckAmount.focus();
            return;
        }

        try {
            const response = await fetch('/cheques/api', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: new URLSearchParams({
                    numero: newCheckNumber.value,
                    tipoCheque: document.getElementById('nuevo-cheque-tipo').value,
                    banco: document.getElementById('nuevo-cheque-banco').value,
                    importe: String(amount),
                    fechaEmision: newCheckIssueDate.value,
                    fechaVencimiento: newCheckDueDate.value,
                    librador: document.getElementById('nuevo-cheque-librador').value,
                    beneficiario: document.getElementById('nuevo-cheque-beneficiario').value
                })
            });
            if (!response.ok) throw new Error('No se pudo agregar el cheque.');

            const cheque = await response.json();
            const label = `${cheque.numero} — ${cheque.banco} — ${formatCurrency(Number(cheque.importe))}`;
            const option = new Option(label, cheque.id, true, true);
            option.dataset.importe = cheque.importe;
            checkInput.add(option);
            cargarMontoDelCheque();
            closeNewCheckModal();
        } catch (error) {
            newCheckHelp.textContent = 'No se pudo agregar el cheque. Verificá que el número y banco no estén repetidos.';
            newCheckNumber.focus();
        }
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
                    numeroFactura: invoiceNumber.value,
                    formaPago: type === 'factura-venta' ? '' : selectedPaymentMethod(),
                    bancoPago: bankInput.disabled ? '' : bankInput.value,
                    chequeId: checkInput.disabled ? '' : checkInput.value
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
            updateClientDebt();

            document.getElementById('historial-vacio')?.remove();
            const row = document.createElement('tr');
            row.dataset.movimientoId = movimiento.id;
            row.dataset.tipo = movimiento.tipoCodigo;
            row.dataset.monto = movimiento.montoValor;
            row.dataset.comprobante = movimiento.comprobante;
            row.dataset.formaPago = movimiento.formaPago || '';
            row.dataset.bancoPago = movimiento.bancoPago || '';
            row.dataset.chequeId = movimiento.chequeId || '';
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
