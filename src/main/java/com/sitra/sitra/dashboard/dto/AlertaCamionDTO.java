package com.sitra.sitra.dashboard.dto;

import java.time.LocalDate;
import java.util.List;

public record AlertaCamionDTO(
        Long camionId,
        String patente,
        List<DocumentoAlertaDTO> documentos) {
}
