package com.sitra.sitra.proveedor;

import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.TipoEstado;
import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;

/* ENDPOINTS
*           /proveedores --> muestra lista de proveedores
* */
@Controller
@RequestMapping("/proveedores")
public class ProveedorController {
    private final ProveedorRepository proveedorRepository;
    private final ProveedorService proveedorService;
    private final MovimientoProveedorRepository movimientoProveedorRepository;
    private final ChequeRepository chequeRepository;

    @Autowired
    public ProveedorController(ProveedorRepository proveedorRepository, ProveedorService proveedorService,
                               MovimientoProveedorRepository movimientoProveedorRepository, ChequeRepository chequeRepository){
        this.proveedorRepository = proveedorRepository;
        this.proveedorService = proveedorService;
        this.movimientoProveedorRepository = movimientoProveedorRepository;
        this.chequeRepository = chequeRepository;
    }

    @GetMapping
    public String listarProveedores(Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        model.addAttribute("proveedores", proveedorRepository.findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(usuarioId));
        model.addAttribute("saldoTotal", proveedorService.calcularSaldoTotalFormateado(usuarioId));
        model.addAttribute("chequesDisponibles", chequesDisponibles(usuarioId));
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicioSemana = ahora.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        LocalDateTime inicioMes = ahora.toLocalDate().withDayOfMonth(1).atStartOfDay();
        model.addAttribute("pendienteSemana", formatearPendiente(movimientoProveedorRepository.findAllByUsuarioId(usuarioId).stream()
                .filter(m -> !m.getFecha().isBefore(inicioSemana))
                .map(m -> "factura-compra".equals(m.getTipo()) ? m.getMonto() : m.getMonto().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        model.addAttribute("pendienteMes", formatearPendiente(movimientoProveedorRepository.findAllByUsuarioId(usuarioId).stream()
                .filter(m -> !m.getFecha().isBefore(inicioMes))
                .map(m -> "factura-compra".equals(m.getTipo()) ? m.getMonto() : m.getMonto().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        return "proveedores/listaProveedores";
    }

    private String formatearPendiente(BigDecimal importe) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return "$ " + new DecimalFormat("#,##0.00", simbolos).format(importe);
    }

    @GetMapping("/detalle/{cuit}")
    public String verDetalle(@PathVariable String cuit, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        model.addAttribute("proveedor", proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow());
        model.addAttribute("movimientos", movimientoProveedorRepository.findByProveedorCuitAndUsuarioIdOrderByFechaDescIdDesc(cuit, usuarioId));
        model.addAttribute("chequesDisponibles", chequesDisponibles(usuarioId));
        return "proveedores/detalleProveedor";
    }

    @PostMapping("/detalle/{cuit}/movimientos")
    @ResponseBody
    public MovimientoProveedorResponse registrarMovimiento(@PathVariable String cuit,
                                                            @RequestParam(name = "tipo") String tipo,
                                                            @RequestParam(name = "monto", required = false) BigDecimal monto,
                                                            @RequestParam(name = "tipoFactura", required = false) String tipoFactura,
                                                            @RequestParam(name = "numeroFactura", required = false) String numeroFactura,
                                                            @RequestParam(name = "formaPago", required = false) String formaPago,
                                                            @RequestParam(name = "bancoPago", required = false) String bancoPago,
                                                            @RequestParam(name = "chequeId", required = false) Long chequeId,
                                                            HttpSession session) {
        MovimientoProveedor movimiento = proveedorService.registrarMovimiento(cuit, usuarioId(session), tipo, monto, tipoFactura, numeroFactura, formaPago, bancoPago, chequeId);
        return new MovimientoProveedorResponse(
                movimiento.getId(),
                movimiento.getTipo(),
                movimiento.getMonto(),
                movimiento.getFechaFormateada(),
                movimiento.getTipoDescripcion(),
                movimiento.getTipoClase(),
                movimiento.getComprobante(),
                movimiento.getMontoFormateado(),
                movimiento.getMontoClase(),
                movimiento.getSaldoPosteriorFormateado(),
                movimiento.getSaldoPosterior(),
                movimiento.getFormaPago(),
                movimiento.getBancoPago(),
                movimiento.getChequeId()
        );
    }

    @PutMapping("/detalle/{cuit}/movimientos/{movimientoId}")
    @ResponseBody
    public void editarMovimiento(@PathVariable String cuit, @PathVariable Long movimientoId,
                                 @RequestParam String tipo, @RequestParam BigDecimal monto,
                                 @RequestParam(required = false) String tipoFactura,
                                 @RequestParam(required = false) String numeroFactura,
                                 @RequestParam(required = false) String formaPago,
                                 @RequestParam(required = false) String bancoPago,
                                 @RequestParam(required = false) Long chequeId,
                                 HttpSession session) {
        proveedorService.editarMovimiento(cuit, usuarioId(session), movimientoId, tipo, monto, tipoFactura, numeroFactura, formaPago, bancoPago, chequeId);
    }

    @DeleteMapping("/detalle/{cuit}/movimientos/{movimientoId}")
    @ResponseBody
    public void eliminarMovimiento(@PathVariable String cuit, @PathVariable Long movimientoId, HttpSession session) {
        proveedorService.eliminarMovimiento(cuit, usuarioId(session), movimientoId);
    }

    public record MovimientoProveedorResponse(Long id, String tipoCodigo, BigDecimal montoValor, String fecha, String tipo, String tipoClase, String comprobante, String monto,
                                              String montoClase, String saldo, BigDecimal saldoActual, String formaPago,
                                              String bancoPago, Long chequeId) {
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("proveedor", new Proveedor());
        return "proveedores/formularioProveedor";
    }

    @GetMapping("/editar/{cuit}")
    public String mostrarFormularioEditar(@PathVariable String cuit, Model model, HttpSession session) {
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId(session)).orElseThrow();
        model.addAttribute("proveedor", proveedor);
        return "proveedores/formularioProveedor";
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardarProveedor(@ModelAttribute("proveedor") Proveedor proveedor,
                                   @RequestParam(required = false) String cuitOriginal,
                                   HttpSession session) {
        Long usuarioId = usuarioId(session);
        if (cuitOriginal != null && !cuitOriginal.isBlank()) {
            Proveedor proveedorActual = proveedorRepository.findByCuitAndUsuarioId(cuitOriginal, usuarioId).orElseThrow();
            proveedor.setActivo(proveedorActual.isActivo());
            proveedor.setSaldoActual(proveedorActual.getSaldoActual());
            proveedor.setUsuarioId(usuarioId);

            // El CUIT es la clave primaria: se actualiza la entidad existente para
            // evitar que una edición termine insertando un proveedor nuevo.
            proveedorActual.setRazonSocial(proveedor.getRazonSocial());
            proveedorActual.setDireccion(proveedor.getDireccion());
            proveedorActual.setCiudad(proveedor.getCiudad());
            proveedorActual.setProvincia(proveedor.getProvincia());
            proveedorActual.setPais(proveedor.getPais());
            proveedorActual.setCodigoPostal(proveedor.getCodigoPostal());
            proveedorActual.setTelefono(proveedor.getTelefono());
            proveedorActual.setEmail(proveedor.getEmail());
            proveedorActual.setSaldoLimite(proveedor.getSaldoLimite());
            if (!cuitOriginal.equals(proveedor.getCuit())) {
                List<MovimientoProveedor> movimientos = movimientoProveedorRepository
                        .findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuitOriginal, usuarioId);
                movimientos.forEach(movimiento -> movimiento.setProveedorCuit(proveedor.getCuit()));
                movimientoProveedorRepository.saveAll(movimientos);
                proveedorRepository.delete(proveedorActual);
                proveedorRepository.save(proveedor);
            } else {
                proveedorRepository.save(proveedorActual);
            }
        } else {
            proveedor.setActivo(true);
            proveedor.setUsuarioId(usuarioId);
            if (proveedor.getSaldoActual() == null) {
                proveedor.setSaldoActual(BigDecimal.ZERO);
            }
            proveedorRepository.save(proveedor);
        }
        return "redirect:/proveedores";
    }

    @PostMapping("/eliminar/{cuit}")
    public String eliminarProveedor(@PathVariable String cuit, HttpSession session) {
        Long usuarioId = usuarioId(session);
        proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).ifPresent(proveedor -> {
            if (movimientoProveedorRepository.existsByProveedorCuitAndUsuarioId(cuit, usuarioId)) {
                proveedor.setActivo(false);
                proveedorRepository.save(proveedor);
            } else {
                proveedorRepository.delete(proveedor);
            }
        });

        return "redirect:/proveedores";
    }
    // Reactivación de un proveedor dado de baja lógica
    @PostMapping("/reactivar/{cuit}")
    public String reactivarProveedor(@PathVariable String cuit, HttpSession session) {
        proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId(session)).ifPresent(proveedor -> {
            proveedor.setActivo(true);
            proveedorRepository.save(proveedor);
        });

        return "redirect:/proveedores";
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
