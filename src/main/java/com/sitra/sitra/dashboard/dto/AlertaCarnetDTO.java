package com.sitra.sitra.dashboard.dto;

import java.time.LocalDate;

public record AlertaCarnetDTO(
        Long choferId,
        String nombre,
        String dni,
        LocalDate fechaVencimiento) {
}
