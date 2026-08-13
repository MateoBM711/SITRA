document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modal-movimiento-lista');
    const form = document.getElementById('form-movimiento-lista');
    const supplierInput = document.getElementById('proveedor-movimiento');
    const supplierCuitInput = document.getElementById('proveedor-movimiento-cuit');
    const supplierOptions = [...document.querySelectorAll('#proveedores-movimiento option')];
    const supplierDebt = document.getElementById('deuda-proveedor-movimiento');
    const supplierDebtAmount = document.getElementById('importe-deuda-proveedor-movimiento');
    const amountInput = document.getElementById('monto-movimiento-lista');
    const amountHelp = document.getElementById('ayuda-movimiento-lista');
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
        const isInvoice = type === 'factura-compra';
        const isTotalPayment = type === 'pago-total';
        amountInput.disabled = isTotalPayment;
        amountInput.required = !isTotalPayment;
        if (isTotalPayment) amountInput.value = '';
        invoiceData.hidden = false;
        paymentData.hidden = isInvoice;
        updatePaymentMethodFields();
        amountHelp.textContent = isTotalPayment
            ? 'Se cancelará la deuda actual del proveedor seleccionado.'
            : isInvoice ? 'El importe aumentará la deuda con el proveedor.' : 'El importe reducirá la deuda con el proveedor.';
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

    function selectSupplierFromInput() {
        const option = supplierOptions.find((item) => item.value === supplierInput.value);
        supplierCuitInput.value = option?.dataset.proveedorCuit || '';
        supplierInput.setCustomValidity(option ? '' : 'Seleccioná un proveedor de las coincidencias.');
        supplierDebt.hidden = !option;

        if (option) {
            const balance = Number(option.dataset.proveedorSaldo);
            const debt = Number.isFinite(balance) && balance < 0 ? Math.abs(balance) : 0;
            supplierDebtAmount.textContent = formatCurrency(debt);
        }
    }

    function closeModal() {
        modal.hidden = true;
        form.reset();
        supplierCuitInput.value = '';
        supplierDebt.hidden = true;
        amountInput.disabled = false;
        updateMovementFields();
    }

    document.getElementById('abrir-modal-movimiento').addEventListener('click', () => {
        modal.hidden = false;
        updateMovementFields();
        window.setTimeout(() => supplierInput.focus(), 0);
    });
    document.getElementById('cerrar-modal-movimiento').addEventListener('click', closeModal);
    document.getElementById('cancelar-modal-movimiento').addEventListener('click', closeModal);
    modal.addEventListener('click', (event) => {
        if (event.target === modal) closeModal();
    });
    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && !modal.hidden) closeModal();
    });
    movementTypes.forEach((input) => input.addEventListener('change', updateMovementFields));
    paymentTypes.forEach((input) => input.addEventListener('change', updatePaymentMethodFields));
    checkInput.addEventListener('change', cargarMontoDelCheque);
    supplierInput.addEventListener('input', selectSupplierFromInput);
    supplierInput.addEventListener('change', selectSupplierFromInput);
    amountInput.addEventListener('input', () => {
        const cents = amountInput.value.replace(/\D/g, '');
        amountInput.value = cents ? formatCurrency(Number(cents) / 100) : '';
        amountInput.setCustomValidity('');
    });
    invoiceNumber.addEventListener('input', () => {
        invoiceNumber.value = formatInvoiceNumber(invoiceNumber.value);
    });

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        selectSupplierFromInput();
        if (!supplierCuitInput.value) {
            form.reportValidity();
            supplierInput.focus();
            return;
        }

        const type = selectedType();
        const amount = type === 'pago-total' ? null : parseCurrency(amountInput.value);
        if (type !== 'pago-total' && (!Number.isFinite(amount) || amount <= 0)) {
            amountInput.setCustomValidity('Ingresá un monto válido, por ejemplo: $ 1.250,00.');
            form.reportValidity();
            amountInput.focus();
            return;
        }

        try {
            const response = await fetch(`/proveedores/detalle/${encodeURIComponent(supplierCuitInput.value)}/movimientos`, {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: new URLSearchParams({
                    tipo: type,
                    monto: amount === null ? '' : String(amount),
                    tipoFactura: invoiceType.value,
                    numeroFactura: invoiceNumber.value,
                    formaPago: type === 'factura-compra' ? '' : selectedPaymentMethod(),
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
