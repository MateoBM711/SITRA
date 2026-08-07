package com.sitra.sitra.dashboard;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.cheques.TipoEstado;
import com.sitra.sitra.choferes.Chofer;
import com.sitra.sitra.choferes.ChoferRepository;
import com.sitra.sitra.clientes.ClienteRepository;
import com.sitra.sitra.dashboard.dto.AlertaCamionDTO;
import com.sitra.sitra.dashboard.dto.AlertaCarnetDTO;
import com.sitra.sitra.dashboard.dto.DashboardDTO;
import com.sitra.sitra.dashboard.dto.DocumentoAlertaDTO;
import com.sitra.sitra.documento.Documento;
import com.sitra.sitra.documento.DocumentoRepository;
import com.sitra.sitra.proveedor.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private static final int DIAS_ALERTA_CARNET = 30;

    private final ClienteRepository clienteRepository;
    private final ProveedorRepository proveedorRepository;
    private final ChequeRepository chequeRepository;
    private final DocumentoRepository documentoRepository;
    private final ChoferRepository choferRepository;

    public DashboardService(ClienteRepository clienteRepository,
                            ProveedorRepository proveedorRepository,
                            ChequeRepository chequeRepository,
                            DocumentoRepository documentoRepository,
                            ChoferRepository choferRepository) {
        this.clienteRepository = clienteRepository;
        this.proveedorRepository = proveedorRepository;
        this.chequeRepository = chequeRepository;
        this.documentoRepository = documentoRepository;
        this.choferRepository = choferRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDTO obtenerResumen(Long usuarioId) {
        LocalDate hoy = LocalDate.now();
        List<Documento> documentosActivos = documentoRepository.findByUsuarioIdAndActivoTrue(usuarioId);

        List<AlertaCamionDTO> camionesConDocumentosVencidos = agruparAlertasCamiones(
                documentosActivos, Documento::isVencido);
        List<AlertaCamionDTO> camionesConDocumentosProximosAVencer = agruparAlertasCamiones(
                documentosActivos, Documento::isProximoAVencer);

        List<Chofer> choferesActivos = choferRepository
                .findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId)
                .stream()
                .filter(Chofer::isActivo)
                .toList();

        List<AlertaCarnetDTO> carnetsVencidos = alertasCarnet(
                choferesActivos, chofer -> chofer.getVencimientoCarnet() != null
                        && chofer.getVencimientoCarnet().isBefore(hoy));
        List<AlertaCarnetDTO> carnetsProximosAVencer = alertasCarnet(
                choferesActivos, chofer -> chofer.getVencimientoCarnet() != null
                        && !chofer.getVencimientoCarnet().isBefore(hoy)
                        && !chofer.getVencimientoCarnet().isAfter(hoy.plusDays(DIAS_ALERTA_CARNET)));

        return new DashboardDTO(
                saldo(clienteRepository.obtenerSaldoTotal(usuarioId)),
                saldo(proveedorRepository.obtenerSaldoTotal(usuarioId)),
                calcularMontoDisponibleCheques(usuarioId),
                camionesConDocumentosVencidos,
                camionesConDocumentosProximosAVencer,
                carnetsVencidos,
                carnetsProximosAVencer
        );
    }

    private BigDecimal calcularMontoDisponibleCheques(Long usuarioId) {
        return chequeRepository.findByUsuarioId(usuarioId).stream()
                .filter(cheque -> cheque.getEstado() == TipoEstado.DISPONIBLE)
                .map(Cheque::getImporte)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<AlertaCamionDTO> agruparAlertasCamiones(List<Documento> documentos,
                                                           Predicate<Documento> condicion) {
        Map<Long, List<Documento>> documentosPorCamion = documentos.stream()
                .filter(documento -> documento.getCamion() != null && documento.getCamion().isActivo())
                .filter(condicion)
                .sorted(Comparator.comparing(Documento::getFechaVencimiento))
                .collect(Collectors.groupingBy(
                        documento -> documento.getCamion().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()));

        List<AlertaCamionDTO> alertas = new ArrayList<>();
        for (List<Documento> documentosCamion : documentosPorCamion.values()) {
            Documento primerDocumento = documentosCamion.getFirst();
            Camion camion = primerDocumento.getCamion();
            List<DocumentoAlertaDTO> documentosAlerta = documentosCamion.stream()
                    .map(documento -> new DocumentoAlertaDTO(
                            documento.getTipo().getDescripcion(),
                            documento.getFechaVencimiento()))
                    .toList();

            alertas.add(new AlertaCamionDTO(
                    camion.getId(),
                    camion.getPatente(),
                    documentosAlerta));
        }
        return List.copyOf(alertas);
    }

    private List<AlertaCarnetDTO> alertasCarnet(List<Chofer> choferes, Predicate<Chofer> condicion) {
        return choferes.stream()
                .filter(condicion)
                .sorted(Comparator.comparing(Chofer::getVencimientoCarnet))
                .map(chofer -> new AlertaCarnetDTO(
                        chofer.getId(),
                        chofer.getNombre(),
                        chofer.getDni(),
                        chofer.getVencimientoCarnet()))
                .toList();
    }

    private BigDecimal saldo(Double saldo) {
        return saldo == null ? BigDecimal.ZERO : BigDecimal.valueOf(saldo);
    }
}
