package com.sitra.sitra.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDTO(
        BigDecimal saldoClientes,
        BigDecimal saldoProveedores,
        BigDecimal montoDisponibleCheques,
        List<AlertaCamionDTO> camionesConDocumentosVencidos,
        List<AlertaCamionDTO> camionesConDocumentosProximosAVencer,
        List<AlertaCarnetDTO> choferesConCarnetVencido,
        List<AlertaCarnetDTO> choferesConCarnetProximoAVencer) {
}
