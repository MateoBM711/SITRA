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

    // El saldo se obtiene siempre del texto visible; 450230.00 es el respaldo inicial solicitado.
    const parsedBalance = parseCurrency(principalBalance.textContent);
    let currentBalance = Number.isFinite(parsedBalance) ? parsedBalance : 450230.00;

    function parseCurrency(value) {
        const normalized = value.replace(/[^\d,-]/g, '').replace(',', '.');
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
            balanceElement.classList.toggle('saldo-valor--a-favor', currentBalance > 0);
            balanceElement.classList.toggle('saldo-valor--deudor', currentBalance < 0);
        });
    }

    function selectedType() {
        return document.querySelector('input[name="tipoMovimiento"]:checked').value;
    }

    function updateAmountField() {
        const isTotalPayment = selectedType() === 'cobro-total';
        const isInvoice = selectedType() === 'factura-venta';
        amountInput.disabled = isTotalPayment;
        amountInput.required = !isTotalPayment;
        amountInput.value = isTotalPayment ? formatCurrency(currentBalance) : '';
        invoiceData.classList.toggle('hidden', !isInvoice);
        invoiceData.setAttribute('aria-hidden', String(!isInvoice));
        amountHelp.textContent = isTotalPayment
            ? `Se cancelará el saldo actual de ${formatCurrency(currentBalance)}.`
            : selectedType() === 'factura-venta'
                ? 'El importe aumentará la deuda del cliente.'
                : 'El importe aumentará el saldo a favor del cliente.';
    }

    function resetForm() {
        form.reset();
        amountInput.disabled = false;
        amountInput.required = true;
        updateAmountField();
    }

    function closeModal() {
        modal.classList.add('hidden');
        resetForm();
    }

    function openModal() {
        modal.classList.remove('hidden');
        updateAmountField();
        window.setTimeout(() => amountInput.focus(), 0);
    }

    document.getElementById('abrir-modal-saldo').addEventListener('click', openModal);
    document.getElementById('cancelar-modal').addEventListener('click', closeModal);
    document.getElementById('cerrar-modal').addEventListener('click', closeModal);
    radios.forEach((radio) => radio.addEventListener('change', updateAmountField));

    amountInput.addEventListener('input', () => {
        // Máscara monetaria: los dígitos ingresados representan centavos.
        // Ej.: $ 100,00 + "0" se transforma en $ 1.000,00.
        const cents = amountInput.value.replace(/\D/g, '');
        amountInput.value = cents ? formatCurrency(Number(cents) / 100) : '';
        amountInput.setCustomValidity('');
    });

    invoiceNumber.addEventListener('input', () => {
        const digits = invoiceNumber.value.replace(/\D/g, '').slice(0, 13);
        invoiceNumber.value = digits.length > 5
            ? `${digits.slice(0, 5)}-${digits.slice(5)}`
            : digits;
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
        const amount = type === 'cobro-total' ? currentBalance : parseCurrency(amountInput.value);

        if (!Number.isFinite(amount) || amount <= 0) {
            amountInput.setCustomValidity('Ingresá un monto válido, por ejemplo: $ 1.250,00.');
            form.reportValidity();
            amountInput.focus();
            return;
        }

        try {
            const response = await fetch(`/clientes/detalle/${encodeURIComponent(form.dataset.clienteId)}/movimientos`, {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: new URLSearchParams({
                    tipo: type,
                    monto: String(amount),
                    tipoFactura: invoiceType.value,
                    numeroFactura: invoiceNumber.value
                })
            });

            if (!response.ok) throw new Error('No se pudo guardar el movimiento.');

            const movimiento = await response.json();
            currentBalance = Number(movimiento.saldoActual);
            principalBalance.textContent = formatCurrency(currentBalance);
            detailBalance.textContent = formatCurrency(currentBalance);
            updateBalanceAppearance();

            document.getElementById('historial-vacio')?.remove();
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${movimiento.fecha}</td>
                <td><span class="movimiento-tipo ${movimiento.tipoClase}">${movimiento.tipo}</span></td>
                <td>${movimiento.comprobante}</td>
                <td class="${movimiento.montoClase}">${movimiento.monto}</td>
                <td>${movimiento.saldo}</td>`;
            historyBody.prepend(row);
            closeModal();
        } catch (error) {
            amountInput.setCustomValidity('No se pudo guardar el movimiento. Intentá nuevamente.');
            form.reportValidity();
            amountInput.focus();
        }
    });
});
