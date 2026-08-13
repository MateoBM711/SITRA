document.addEventListener('DOMContentLoaded', () => {
    const choferInput = document.getElementById('chofer');
    const camionInput = document.getElementById('camion');

    function actualizarCamionesDisponibles() {
        const choferId = choferInput.value;

        Array.from(camionInput.options).forEach((option) => {
            if (!option.value) return;

            const disponible = Boolean(choferId) && option.dataset.choferId === choferId;
            option.hidden = !disponible;
            option.disabled = !disponible;
        });

        const camionSeleccionado = camionInput.selectedOptions[0];
        if (camionSeleccionado && camionSeleccionado.value && camionSeleccionado.disabled) {
            camionInput.value = '';
        }
    }

    choferInput.addEventListener('change', actualizarCamionesDisponibles);
    actualizarCamionesDisponibles();

    const currencyInputs = [
        document.getElementById('precioCombustible'),
        document.getElementById('ingresoBruto'),
        document.getElementById('gastoChofer')
    ];

    function formatCurrency(value) {
        return `$ ${value.toLocaleString('es-AR', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}`;
    }

    function parseCurrency(value) {
        const normalized = value.replace(/[^\d,-]/g, '').replace(/\./g, '').replace(',', '.');
        return Number.parseFloat(normalized);
    }

    function parseInitialValue(value) {
        if (value.includes(',') || value.includes('$')) return parseCurrency(value);
        return Number.parseFloat(value);
    }

    currencyInputs.forEach((input) => {
        const initialValue = parseInitialValue(input.value);
        if (Number.isFinite(initialValue)) input.value = formatCurrency(initialValue);

        input.addEventListener('input', () => {
            const cents = input.value.replace(/\D/g, '');
            input.value = cents ? formatCurrency(Number(cents) / 100) : '';
            input.setCustomValidity('');
        });
    });

    const kilometrosInput = document.getElementById('kilometros');
    const litrosInput = document.getElementById('litrosCombustible');
    const consumoInput = document.getElementById('consumoCombustible');

    function actualizarConsumoCombustible() {
        const kilometros = Number.parseFloat(kilometrosInput.value);
        const litros = Number.parseFloat(litrosInput.value);

        consumoInput.value = Number.isFinite(kilometros) && kilometros > 0 && Number.isFinite(litros) && litros >= 0
            ? `${(litros / (kilometros / 100)).toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} L/100 km`
            : '';
    }

    kilometrosInput.addEventListener('input', actualizarConsumoCombustible);
    litrosInput.addEventListener('input', actualizarConsumoCombustible);

    const gastoChoferInput = document.getElementById('gastoChofer');
    const porcentajePagoChoferInput = document.getElementById('porcentajePagoChofer');

    function actualizarGastoChofer() {
        const ingresoBruto = parseCurrency(document.getElementById('ingresoBruto').value);
        const porcentajePagoChofer = Number.parseFloat(porcentajePagoChoferInput.value);
        gastoChoferInput.value = Number.isFinite(ingresoBruto) && ingresoBruto >= 0
            && Number.isFinite(porcentajePagoChofer)
            ? formatCurrency(ingresoBruto * (porcentajePagoChofer / 100))
            : '';
    }

    document.getElementById('ingresoBruto').addEventListener('input', actualizarGastoChofer);
    porcentajePagoChoferInput.addEventListener('change', actualizarGastoChofer);

    function actualizarPorcentajePagoChofer() {
        const ingresoBruto = parseCurrency(document.getElementById('ingresoBruto').value);
        const gastoChofer = parseCurrency(gastoChoferInput.value);
        if (!Number.isFinite(ingresoBruto) || ingresoBruto <= 0 || !Number.isFinite(gastoChofer) || gastoChofer < 0) {
            return;
        }

        const porcentaje = Math.round((gastoChofer / ingresoBruto) * 10000) / 100;
        let opcion = Array.from(porcentajePagoChoferInput.options)
            .find((option) => Number.parseFloat(option.value) === porcentaje);

        if (!opcion) {
            opcion = new Option(
                `${porcentaje.toLocaleString('es-AR', { maximumFractionDigits: 2 })}%`,
                String(porcentaje),
                true,
                true
            );
            porcentajePagoChoferInput.add(opcion);
        }

        porcentajePagoChoferInput.value = opcion.value;
    }

    gastoChoferInput.addEventListener('input', actualizarPorcentajePagoChofer);

    document.querySelector('.viaje-form').addEventListener('submit', (event) => {
        for (const input of currencyInputs) {
            const amount = parseCurrency(input.value);
            if (!Number.isFinite(amount) || amount < 0) {
                event.preventDefault();
                input.setCustomValidity('Ingresá un monto válido, por ejemplo: $ 1.000,00.');
                input.reportValidity();
                input.focus();
                return;
            }
            input.value = String(amount);
        }
    });
});
