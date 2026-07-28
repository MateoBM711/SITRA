package com.sitra.sitra.controller;

import com.sitra.sitra.model.Cliente;
import com.sitra.sitra.model.MovimientoCliente;
import com.sitra.sitra.repository.ClienteRepository;
import com.sitra.sitra.repository.MovimientoClienteRepository;
import com.sitra.sitra.service.ClienteService;
import com.sitra.sitra.service.exception.ClienteValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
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

    @Autowired
    public ClienteController(ClienteRepository clienteRepository, ClienteService clienteService,
                             MovimientoClienteRepository movimientoClienteRepository) {
        this.clienteRepository = clienteRepository;
        this.clienteService = clienteService;
        this.movimientoClienteRepository = movimientoClienteRepository;
    }

    // Mostrar lista de clientes
    @GetMapping
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteRepository.findAllByOrderByActivoDescRazonSocialAsc());
        model.addAttribute("saldoTotal", clienteService.calcularSaldoTotalFormateado());
        return "clientes/listaClientes";
    }

    // Mostrar formulario de alta de clientes
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/formularioCliente";
    }

    // Mostrar formulario de edicion de cliente
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow();
        model.addAttribute("cliente", cliente);
        return "clientes/formularioCliente";
    }

    // Procesar el guardado
    @PostMapping("/guardar")
    public String guardarCliente(@ModelAttribute("cliente") Cliente cliente,
                                 BindingResult result,
                                 Model model) {

        if (cliente.getId() != null && cliente.getId() > 0) {
            clienteRepository.findById(cliente.getId()).ifPresent(clienteActual -> {
                cliente.setActivo(clienteActual.isActivo());
                cliente.setSaldoActual(clienteActual.getSaldoActual());
            });
        } else {
            cliente.setActivo(true);
            if (cliente.getSaldoActual() == null) {
                cliente.setSaldoActual(BigDecimal.ZERO);
            }
        }

        try {
            clienteService.validarUnicidad(cliente);
        } catch (ClienteValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) ->
                    result.rejectValue(campo, "duplicado", mensaje));
        }

        if (result.hasErrors()) {
            return "clientes/formularioCliente";
        }

        clienteRepository.save(cliente);
        return "redirect:/clientes";
    }


    // Elimina definitivamente los clientes sin historial; conserva una baja lógica si ya tienen movimientos.
    @PostMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id) {
        clienteRepository.findById(id).ifPresent(cliente -> {
            if (movimientoClienteRepository.existsByClienteId(id)) {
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
    public String reactivarCliente(@PathVariable Long id) {
        clienteRepository.findById(id).ifPresent(cliente -> {
            cliente.setActivo(true);
            clienteRepository.save(cliente);
        });

        return "redirect:/clientes";
    }

    //Ver detalle del cliente
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", clienteRepository.findById(id).orElseThrow());
        model.addAttribute("movimientos", movimientoClienteRepository.findByClienteIdOrderByFechaDescIdDesc(id));
        return "clientes/detalleCliente";
    }

    //Mostrar movimientos del cliente
    @PostMapping("/detalle/{id}/movimientos")
    @ResponseBody
    public MovimientoClienteResponse registrarMovimiento(@PathVariable Long id,
                                                          @RequestParam(name = "tipo") String tipo,
                                                          @RequestParam(name = "monto", required = false) BigDecimal monto,
                                                          @RequestParam(name = "tipoFactura", required = false) String tipoFactura,
                                                          @RequestParam(name = "numeroFactura", required = false) String numeroFactura) {
        MovimientoCliente movimiento = clienteService.registrarMovimiento(id, tipo, monto, tipoFactura, numeroFactura);
        return new MovimientoClienteResponse(
                movimiento.getId(), movimiento.getTipo(), movimiento.getMonto(), movimiento.getFechaFormateada(), movimiento.getTipoDescripcion(), movimiento.getTipoClase(),
                movimiento.getComprobante(), movimiento.getMontoFormateado(), movimiento.getMontoClase(),
                movimiento.getSaldoPosteriorFormateado(), movimiento.getSaldoPosterior()
        );
    }

    @PutMapping("/detalle/{id}/movimientos/{movimientoId}")
    @ResponseBody
    public void editarMovimiento(@PathVariable Long id, @PathVariable Long movimientoId,
                                 @RequestParam String tipo, @RequestParam BigDecimal monto,
                                 @RequestParam(required = false) String tipoFactura,
                                 @RequestParam(required = false) String numeroFactura) {
        clienteService.editarMovimiento(id, movimientoId, tipo, monto, tipoFactura, numeroFactura);
    }

    @DeleteMapping("/detalle/{id}/movimientos/{movimientoId}")
    @ResponseBody
    public void eliminarMovimiento(@PathVariable Long id, @PathVariable Long movimientoId) {
        clienteService.eliminarMovimiento(id, movimientoId);
    }

    public record MovimientoClienteResponse(Long id, String tipoCodigo, BigDecimal montoValor, String fecha, String tipo, String tipoClase, String comprobante,
                                            String monto, String montoClase, String saldo, BigDecimal saldoActual) {
    }

}
