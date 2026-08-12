package com.sitra.sitra.clientes;

import com.sitra.sitra.usuarios.AuthService;
import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.cheques.TipoEstado;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
/*     ENDPOINTS
*               /clientes --> muestra lista de clientes
*               /clientes/nuevo --> muestra el formulario para agregar un cliente
*               /clientes/editar/{id} --> muestra el formulario para editar los datos de un cliente
*               /clientes/guardar --> procesa el guardado y redirige a /clientes
*               /clientes/eliminar/{id} --> marca como inactivo al cliente con ese id.
*               /clientes/reactivar/{id} --> marca como activo al cliente con ese id.
*               /clientes/detalle/{id} --> muestra los detalles del cliente con ese id. */

@Controller
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteRepository clienteRepository;
    private final ClienteService clienteService;
    private final MovimientoClienteRepository movimientoClienteRepository;
    private final ChequeRepository chequeRepository;

    @Autowired
    public ClienteController(ClienteRepository clienteRepository, ClienteService clienteService,
                             MovimientoClienteRepository movimientoClienteRepository, ChequeRepository chequeRepository) {
        this.clienteRepository = clienteRepository;
        this.clienteService = clienteService;
        this.movimientoClienteRepository = movimientoClienteRepository;
        this.chequeRepository = chequeRepository;
    }

    // Mostrar lista de clientes
    @GetMapping
    public String listarClientes(Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        List<Cliente> clientes = clienteRepository.findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(usuarioId);
        model.addAttribute("clientes", clientes);
        model.addAttribute("chequesDisponibles", chequesDisponibles(usuarioId));
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicioSemana = ahora.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        LocalDateTime inicioUltimosTreintaDias = ahora.minusDays(30);
        PendientesDeCobro pendientes = calcularPendientesDeCobro(clientes, usuarioId, inicioSemana, inicioUltimosTreintaDias);
        model.addAttribute("pendienteSemana", formatearPendiente(pendientes.semana()));
        model.addAttribute("pendienteMes", formatearPendiente(pendientes.ultimosTreintaDias()));
        model.addAttribute("saldoTotal", formatearPendiente(pendientes.total()));
        return "clientes/listaClientes";
    }

    private PendientesDeCobro calcularPendientesDeCobro(List<Cliente> clientes, Long usuarioId, LocalDateTime inicioSemana,
                                                        LocalDateTime inicioUltimosTreintaDias) {
        BigDecimal pendienteSemana = BigDecimal.ZERO;
        BigDecimal pendienteUltimosTreintaDias = BigDecimal.ZERO;
        BigDecimal pendienteTotal = BigDecimal.ZERO;
        Map<Long, BigDecimal> saldosActuales = clientes.stream()
                .filter(Cliente::isActivo)
                .collect(Collectors.toMap(Cliente::getId, Cliente::getSaldoActual));
        Map<Long, List<MovimientoCliente>> movimientosPorCliente = movimientoClienteRepository.findAllDeClientesActivosOrdenados(usuarioId)
                .stream()
                .collect(Collectors.groupingBy(MovimientoCliente::getClienteId, LinkedHashMap::new, Collectors.toList()));
        saldosActuales.keySet().forEach(clienteId -> movimientosPorCliente.putIfAbsent(clienteId, List.of()));

        for (Map.Entry<Long, List<MovimientoCliente>> entry : movimientosPorCliente.entrySet()) {
            Deque<FacturaPendiente> facturasPendientes = new ArrayDeque<>();
            BigDecimal saldoMovimientos = entry.getValue().stream()
                    .map(this::impacto)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal saldoInicial = saldosActuales.get(entry.getKey()).subtract(saldoMovimientos);
            BigDecimal creditoDisponible = saldoInicial.signum() < 0 ? saldoInicial.negate() : BigDecimal.ZERO;
            if (saldoInicial.signum() > 0) {
                facturasPendientes.addLast(new FacturaPendiente(LocalDateTime.MIN, saldoInicial));
            }

            for (MovimientoCliente movimiento : entry.getValue()) {
            if ("factura-venta".equals(movimiento.getTipo())) {
                BigDecimal montoPendiente = movimiento.getMonto().subtract(creditoDisponible).max(BigDecimal.ZERO);
                creditoDisponible = creditoDisponible.subtract(movimiento.getMonto()).max(BigDecimal.ZERO);
                if (montoPendiente.signum() > 0) {
                    facturasPendientes.addLast(new FacturaPendiente(movimiento.getFecha(), montoPendiente));
                }
            } else {
                BigDecimal cobroRestante = movimiento.getMonto();
                while (cobroRestante.signum() > 0 && !facturasPendientes.isEmpty()) {
                    FacturaPendiente factura = facturasPendientes.removeFirst();
                    BigDecimal aplicado = cobroRestante.min(factura.montoPendiente());
                    cobroRestante = cobroRestante.subtract(aplicado);
                    BigDecimal saldoFactura = factura.montoPendiente().subtract(aplicado);
                    if (saldoFactura.signum() > 0) {
                        facturasPendientes.addFirst(new FacturaPendiente(factura.fecha(), saldoFactura));
                    }
                }
                creditoDisponible = creditoDisponible.add(cobroRestante);
            }
            }

            pendienteSemana = pendienteSemana.add(sumarPendientesDesde(facturasPendientes, inicioSemana));
            pendienteUltimosTreintaDias = pendienteUltimosTreintaDias.add(sumarPendientesDesde(facturasPendientes, inicioUltimosTreintaDias));
            pendienteTotal = pendienteTotal.add(sumarPendientesDesde(facturasPendientes, null));
        }

        return new PendientesDeCobro(pendienteSemana, pendienteUltimosTreintaDias, pendienteTotal);
    }

    private BigDecimal impacto(MovimientoCliente movimiento) {
        return "factura-venta".equals(movimiento.getTipo())
                ? movimiento.getMonto()
                : movimiento.getMonto().negate();
    }

    private BigDecimal sumarPendientesDesde(Deque<FacturaPendiente> facturas, LocalDateTime fechaDesde) {
        return facturas.stream()
                .filter(factura -> fechaDesde == null || !factura.fecha().isBefore(fechaDesde))
                .map(FacturaPendiente::montoPendiente)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String formatearPendiente(BigDecimal importe) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return "$ " + new DecimalFormat("#,##0.00", simbolos).format(importe);
    }

    private record FacturaPendiente(LocalDateTime fecha, BigDecimal montoPendiente) {
    }

    private record PendientesDeCobro(BigDecimal semana, BigDecimal ultimosTreintaDias, BigDecimal total) {
    }

    // Mostrar formulario de alta de clientes
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/formularioCliente";
    }

    // Mostrar formulario de edicion de cliente
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, HttpSession session) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(id, usuarioId(session)).orElseThrow();
        model.addAttribute("cliente", cliente);
        return "clientes/formularioCliente";
    }

    // Procesar el guardado
    @PostMapping("/guardar")
    public String guardarCliente(@ModelAttribute("cliente") Cliente cliente,
                                 BindingResult result,
                                 Model model,
                                 HttpSession session) {
        Long usuarioId = usuarioId(session);

        if (cliente.getId() != null && cliente.getId() > 0) {
            Cliente clienteActual = clienteRepository.findByIdAndUsuarioId(cliente.getId(), usuarioId).orElseThrow();
            cliente.setActivo(clienteActual.isActivo());
            cliente.setSaldoActual(clienteActual.getSaldoActual());
        } else {
            cliente.setActivo(true);
            if (cliente.getSaldoActual() == null) {
                cliente.setSaldoActual(BigDecimal.ZERO);
            }
        }
        cliente.setUsuarioId(usuarioId);

        try {
            clienteService.validarUnicidad(cliente, usuarioId);
        } catch (ClienteValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) ->
                    result.rejectValue(campo, "duplicado", mensaje));
        }

        if (result.hasErrors()) {
            return "clientes/formularioCliente";
        }

        try {
            clienteRepository.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("cuit", "duplicado", "Ya existe un cliente con ese CUIT.");
            return "clientes/formularioCliente";
        }
        return "redirect:/clientes";
    }


    // Elimina definitivamente los clientes sin historial; conserva una baja lógica si ya tienen movimientos.
    @PostMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id, HttpSession session) {
        Long usuarioId = usuarioId(session);
        clienteRepository.findByIdAndUsuarioId(id, usuarioId).ifPresent(cliente -> {
            if (movimientoClienteRepository.existsByClienteIdAndUsuarioId(id, usuarioId)) {
                cliente.setActivo(false);
                clienteRepository.save(cliente);
            } else {
                clienteRepository.delete(cliente);
            }
        });

        return "redirect:/clientes";
    }

    // Reactivación de un cliente dado de baja lógica
    @PostMapping("/reactivar/{id}")
    public String reactivarCliente(@PathVariable Long id, HttpSession session) {
        clienteRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(cliente -> {
            cliente.setActivo(true);
            clienteRepository.save(cliente);
        });

        return "redirect:/clientes";
    }

    //Ver detalle del cliente
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        model.addAttribute("cliente", clienteRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow());
        model.addAttribute("movimientos", movimientoClienteRepository.findByClienteIdAndUsuarioIdOrderByFechaDescIdDesc(id, usuarioId));
        model.addAttribute("chequesDisponibles", chequesDisponibles(usuarioId));
        return "clientes/detalleCliente";
    }

    //Mostrar movimientos del cliente
    @PostMapping("/detalle/{id}/movimientos")
    @ResponseBody
    public MovimientoClienteResponse registrarMovimiento(@PathVariable Long id,
                                                          @RequestParam(name = "tipo") String tipo,
                                                          @RequestParam(name = "monto", required = false) BigDecimal monto,
                                                          @RequestParam(name = "tipoFactura", required = false) String tipoFactura,
                                                          @RequestParam(name = "numeroFactura", required = false) String numeroFactura,
                                                          @RequestParam(name = "formaPago", required = false) String formaPago,
                                                          @RequestParam(name = "bancoPago", required = false) String bancoPago,
                                                          @RequestParam(name = "chequeId", required = false) Long chequeId,
                                                          HttpSession session) {
        MovimientoCliente movimiento = clienteService.registrarMovimiento(id, usuarioId(session), tipo, monto, tipoFactura, numeroFactura, formaPago, bancoPago, chequeId);
        return new MovimientoClienteResponse(
                movimiento.getId(), movimiento.getTipo(), movimiento.getMonto(), movimiento.getFechaFormateada(), movimiento.getTipoDescripcion(), movimiento.getTipoClase(),
                movimiento.getComprobante(), movimiento.getMontoFormateado(), movimiento.getMontoClase(),
                movimiento.getSaldoPosteriorFormateado(), movimiento.getSaldoPosterior(), movimiento.getFormaPago(),
                movimiento.getBancoPago(), movimiento.getChequeId()
        );
    }

    @PutMapping("/detalle/{id}/movimientos/{movimientoId}")
    @ResponseBody
    public void editarMovimiento(@PathVariable Long id, @PathVariable Long movimientoId,
                                 @RequestParam String tipo, @RequestParam BigDecimal monto,
                                 @RequestParam(required = false) String tipoFactura,
                                 @RequestParam(required = false) String numeroFactura,
                                 @RequestParam(required = false) String formaPago,
                                 @RequestParam(required = false) String bancoPago,
                                 @RequestParam(required = false) Long chequeId,
                                 HttpSession session) {
        clienteService.editarMovimiento(id, usuarioId(session), movimientoId, tipo, monto, tipoFactura, numeroFactura, formaPago, bancoPago, chequeId);
    }

    @DeleteMapping("/detalle/{id}/movimientos/{movimientoId}")
    @ResponseBody
    public void eliminarMovimiento(@PathVariable Long id, @PathVariable Long movimientoId, HttpSession session) {
        clienteService.eliminarMovimiento(id, usuarioId(session), movimientoId);
    }

    public record MovimientoClienteResponse(Long id, String tipoCodigo, BigDecimal montoValor, String fecha, String tipo, String tipoClase, String comprobante,
                                            String monto, String montoClase, String saldo, BigDecimal saldoActual, String formaPago,
                                            String bancoPago, Long chequeId) {
    }

    private Long usuarioId(HttpSession session) {
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }

    private List<Cheque> chequesDisponibles(Long usuarioId) {
        return chequeRepository.findByUsuarioId(usuarioId).stream()
                .filter(cheque -> cheque.getEstado() == TipoEstado.DISPONIBLE)
                .toList();
    }

}
