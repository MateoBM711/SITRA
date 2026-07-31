package com.sitra.sitra.service;

import com.sitra.sitra.repository.ViajeRepository;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

@Service
public class ViajeService {
    private ViajeRepository viajeRepository;

    public ViajeService(ViajeRepository viajeRepository) {
        this.viajeRepository = viajeRepository;
    }

    public String formatearIngresoBruto(Double ingresoBruto) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return "$ " + format.format(ingresoBruto != null ? ingresoBruto : 0.0);
    }

    public String formatearPrecioCombustible(Double precioCombustible) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return "$" + format.format(precioCombustible != null ? precioCombustible : 0.0);
    }
}
