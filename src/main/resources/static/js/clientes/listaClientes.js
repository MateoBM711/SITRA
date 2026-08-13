document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modal-movimiento-lista');
    const form = document.getElementById('form-movimiento-lista');
    const clientInput = document.getElementById('cliente-movimiento');
    const clientIdInput = document.getElementById('cliente-movimiento-id');
    const clientOptions = [...document.querySelectorAll('#clientes-movimiento option')];
    const amountInput = document.getElementById('monto-movimiento-lista');
    const amountHelp = document.getElementById('ayuda-movimiento-lista');
    const clientDebt = document.getElementById('deuda-cliente-movimiento-lista');
    const clientDebtAmount = clientDebt.querySelector('strong');
    const invoiceData = document.getElementById('datos-factura-lista');
    const invoiceType = document.getElementById('tipo-factura-lista');
    const invoiceNumber = document.getElementById('numero-factura-lista');
    const movementTypes = document.querySelectorAll('input[name="tipoMovimientoLista"]');
    const paymentData = document.getElementById('datos-pago-lista');
    const paymentTypes = document.querySelectorAll('input[name="formaPagoLista"]');
    const bankContainer = document.getElementById('banco-pago-lista-contenedor');
    const bankInput = document.getElementById('banco-pago-lista');
    const checkContainer = document.getElementById('cheque-pago-lista-contenedor');
    const checkInput = document.getElementById('cheque-pago-lista');
    const newCheckModal = document.getElementById('modal-nuevo-cheque-lista');
    const newCheckForm = document.getElementById('form-nuevo-cheque-lista');
    const newCheckNumber = document.getElementById('nuevo-cheque-lista-numero');
    const newCheckAmount = document.getElementById('nuevo-cheque-lista-importe');
    const newCheckIssueDate = document.getElementById('nuevo-cheque-lista-emision');
    const newCheckDueDate = document.getElementById('nuevo-cheque-lista-vencimiento');
    const newCheckHelp = document.getElementById('ayuda-nuevo-cheque-lista');

    function selectedType() {
        return document.querySelector('input[name="tipoMovimientoLista"]:checked').value;
    }

    function selectedPaymentMethod() {
        return document.querySelector('input[name="formaPagoLista"]:checked').value;
    }

    function formatCurrency(value) {
        return `$ ${Math.abs(value).toLocaleString('es-AR', {minimumFractionDigits: 2, maximumFractionDigits: 2})}`;
    }

    function parseCurrency(value) {
        return Number.parseFloat(value.replace(/[^\d,-]/g, '').replace(/\./g, '').replace(',', '.'));
    }

    function formatInvoiceNumber(value) {
        const digits = value.replace(/\D/g, '');
        const pointOfSale = digits.slice(0, 5);
        const number = digits.slice(5, 13);
        return number ? `${pointOfSale}-${number}` : pointOfSale;
    }

    function updateMovementFields() {
        const type = selectedType();
        const isInvoice = type === 'factura-venta';
        const isTotalPayment = type === 'cobro-total';
        amountInput.disabled = isTotalPayment;
        amountInput.required = !isTotalPayment;
        if (isTotalPayment) amountInput.value = '';
        invoiceData.hidden = false;
        paymentData.hidden = isInvoice;
        updatePaymentMethodFields();
        amountHelp.textContent = isTotalPayment
            ? 'Se cancelará la deuda actual del cliente seleccionado.'
            : isInvoice ? 'El importe aumentará la deuda del cliente.' : 'El importe reducirá la deuda del cliente.';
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
        return new Date(today.getTime() - today.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
    }

    function closeNewCheckModal() {
        newCheckModal.hidden = true;
    }

    function openNewCheckModal() {
        newCheckForm.reset();
        const today = todayIso();
        newCheckIssueDate.value = today;
        newCheckDueDate.value = today;
        newCheckDueDate.min = today;
        newCheckHelp.textContent = 'El cheque se registrará como disponible.';
        newCheckModal.hidden = false;
        window.setTimeout(() => newCheckNumber.focus(), 0);
    }

    function selectClientFromInput() {
        const option = clientOptions.find((item) => item.value === clientInput.value);
        clientIdInput.value = option?.dataset.clienteId || '';
        clientInput.setCustomValidity(option ? '' : 'Seleccioná un cliente de las coincidencias.');
        clientDebt.hidden = !option;
        if (option) {
            const balance = Number(option.dataset.clienteSaldo);
            clientDebtAmount.textContent = formatCurrency(Number.isFinite(balance) && balance > 0 ? balance : 0);
        }
    }

    function closeModal() {
        modal.hidden = true;
        form.reset();
        clientIdInput.value = '';
        clientDebt.hidden = true;
        amountInput.disabled = false;
        updateMovementFields();
    }

    document.getElementById('abrir-modal-movimiento').addEventListener('click', () => {
        modal.hidden = false;
        updateMovementFields();
        window.setTimeout(() => clientInput.focus(), 0);
    });
    document.getElementById('cerrar-modal-movimiento').addEventListener('click', closeModal);
    document.getElementById('cancelar-modal-movimiento').addEventListener('click', closeModal);
    document.getElementById('abrir-modal-nuevo-cheque-lista').addEventListener('click', openNewCheckModal);
    document.getElementById('cerrar-modal-nuevo-cheque-lista').addEventListener('click', closeNewCheckModal);
    document.getElementById('cancelar-modal-nuevo-cheque-lista').addEventListener('click', closeNewCheckModal);
    modal.addEventListener('click', (event) => {
        if (event.target === modal) closeModal();
    });
    document.addEventListener('keydown', (event) => {
        if (event.key !== 'Escape') return;
        if (!newCheckModal.hidden) {
            closeNewCheckModal();
        } else if (!modal.hidden) {
            closeModal();
        }
    });
    movementTypes.forEach((input) => input.addEventListener('change', updateMovementFields));
    paymentTypes.forEach((input) => input.addEventListener('change', updatePaymentMethodFields));
    checkInput.addEventListener('change', cargarMontoDelCheque);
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
    clientInput.addEventListener('input', selectClientFromInput);
    clientInput.addEventListener('change', selectClientFromInput);
    amountInput.addEventListener('input', () => {
        const cents = amountInput.value.replace(/\D/g, '');
        amountInput.value = cents ? formatCurrency(Number(cents) / 100) : '';
        amountInput.setCustomValidity('');
    });
    invoiceNumber.addEventListener('input', () => {
        invoiceNumber.value = formatInvoiceNumber(invoiceNumber.value);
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
                    tipoCheque: document.getElementById('nuevo-cheque-lista-tipo').value,
                    banco: document.getElementById('nuevo-cheque-lista-banco').value,
                    importe: String(amount),
                    fechaEmision: newCheckIssueDate.value,
                    fechaVencimiento: newCheckDueDate.value,
                    librador: document.getElementById('nuevo-cheque-lista-librador').value,
                    beneficiario: document.getElementById('nuevo-cheque-lista-beneficiario').value
                })
            });
            if (!response.ok) throw new Error('No se pudo agregar el cheque.');

            const cheque = await response.json();
            const option = new Option(
                `${cheque.numero} — ${cheque.banco} — ${formatCurrency(Number(cheque.importe))}`,
                cheque.id,
                true,
                true
            );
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
        selectClientFromInput();
        if (!clientIdInput.value) {
            form.reportValidity();
            clientInput.focus();
            return;
        }

        const type = selectedType();
        const amount = type === 'cobro-total' ? null : parseCurrency(amountInput.value);
        if (type !== 'cobro-total' && (!Number.isFinite(amount) || amount <= 0)) {
            amountInput.setCustomValidity('Ingresá un monto válido, por ejemplo: $ 1.250,00.');
            form.reportValidity();
            amountInput.focus();
            return;
        }

        try {
            const response = await fetch(`/clientes/detalle/${encodeURIComponent(clientIdInput.value)}/movimientos`, {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: new URLSearchParams({
                    tipo: type,
                    monto: amount === null ? '' : String(amount),
                    tipoFactura: invoiceType.value,
                    numeroFactura: invoiceNumber.value,
                    formaPago: type === 'factura-venta' ? '' : selectedPaymentMethod(),
                    bancoPago: bankInput.disabled ? '' : bankInput.value,
                    chequeId: checkInput.disabled ? '' : checkInput.value
                })
            });
            if (!response.ok) throw new Error('No se pudo guardar el movimiento.');
            window.location.reload();
        } catch (error) {
            amountInput.setCustomValidity('No se pudo guardar el movimiento. Intentá nuevamente.');
            form.reportValidity();
        }
    });
});
