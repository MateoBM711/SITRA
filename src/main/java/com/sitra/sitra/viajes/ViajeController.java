package com.sitra.sitra.viajes;

import com.sitra.sitra.camiones.CamionRepository;
import com.sitra.sitra.choferes.ChoferRepository;
import com.sitra.sitra.clientes.ClienteRepository;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Controller
@RequestMapping("/viajes")
public class ViajeController {
    private final ViajeRepository viajeRepository;
    private final CamionRepository camionRepository;
    private final ChoferRepository choferRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    public ViajeController(ViajeRepository viajeRepository,
                           CamionRepository camionRepository,
                           ChoferRepository choferRepository,
                           ClienteRepository clienteRepository) {
        this.viajeRepository = viajeRepository;
        this.camionRepository = camionRepository;
        this.choferRepository = choferRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public String listarViajes(@RequestParam(required = false) Long choferId, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        var choferFiltro = choferId == null ? null : choferRepository.findByIdAndUsuarioId(choferId, usuarioId).orElseThrow();
        var viajes = choferId == null
                ? viajeRepository.findAllByUsuarioIdOrderByActivoDescFechaDesc(usuarioId)
                : viajeRepository.findAllByChoferIdAndUsuarioIdOrderByActivoDescFechaDesc(choferId, usuarioId);
        LocalDate hoy = LocalDate.now();
        LocalDate inicioSemana = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        model.addAttribute("inicioSemana", inicioSemana);
        model.addAttribute("inicioMes", inicioMes);

        double cobradoTotal = viajes.stream()
                .filter(Viaje::isActivo)
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();
        double cobradoSemana = viajes.stream()
                .filter(viaje -> viaje.isActivo() && viaje.getFecha() != null
                        && !viaje.getFecha().isBefore(inicioSemana) && !viaje.getFecha().isAfter(hoy))
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();
        double cobradoMes = viajes.stream()
                .filter(viaje -> viaje.isActivo() && viaje.getFecha() != null
                        && !viaje.getFecha().isBefore(inicioMes) && !viaje.getFecha().isAfter(hoy))
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();

        model.addAttribute("viajes", viajes);
        model.addAttribute("cobradoSemana", cobradoSemana);
        model.addAttribute("cobradoMes", cobradoMes);
        model.addAttribute("cobradoTotal", cobradoTotal);
        model.addAttribute("choferFiltro", choferFiltro);
        return "viajes/listaViajes";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("viaje", viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).orElseThrow());
        return "viajes/detalleViaje";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model, HttpSession session) {
        model.addAttribute("viaje", new Viaje());
        cargarDatosFormulario(model, usuarioId(session));
        return "viajes/formularioViaje";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        Viaje viaje = viajeRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow();
        model.addAttribute("viaje", viaje);
        cargarDatosFormulario(model, usuarioId);
        return "viajes/formularioViaje";
    }

    @PostMapping("/guardar")
    public String guardarViaje(@ModelAttribute("viaje") Viaje viaje, HttpSession session) {
        Long usuarioId = usuarioId(session);
        if (viaje.getId() != null && viaje.getId() > 0) {
            Viaje viajeActual = viajeRepository.findByIdAndUsuarioId(viaje.getId(), usuarioId).orElseThrow();
            viaje.setActivo(viajeActual.isActivo());
            if (viaje.getFecha() == null) {
                viaje.setFecha(viajeActual.getFecha());
            }
        } else {
            viaje.setActivo(true);
        }
        viaje.setUsuarioId(usuarioId);
        var chofer = choferRepository.findByIdAndUsuarioId(viaje.getChofer().getId(), usuarioId).orElseThrow();
        viaje.setChofer(chofer);
        viaje.setCamion(camionRepository.findByIdAndUsuarioIdAndChoferId(
                viaje.getCamion().getId(), usuarioId, chofer.getId()).orElseThrow());
        viaje.setCliente(clienteRepository.findByIdAndUsuarioId(viaje.getCliente().getId(), usuarioId).orElseThrow());
        viajeRepository.save(viaje);
        return "redirect:/viajes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarViaje(@PathVariable Long id, HttpSession session) {
        viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(viaje -> {
            viaje.setActivo(false);
            viajeRepository.save(viaje);
        });
        return "redirect:/viajes";
    }

    // ReactivaciÃ³n de un viaje dado de baja lÃ³gica.
    @PostMapping("/reactivar/{id}")
    public String reactivarViaje(@PathVariable Long id, HttpSession session) {
        viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(viaje -> {
            viaje.setActivo(true);
            viajeRepository.save(viaje);
        });
        return "redirect:/viajes";
    }

    private void cargarDatosFormulario(Model model, Long usuarioId) {
        model.addAttribute("clientes", clienteRepository.findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(usuarioId));
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        model.addAttribute("camiones", camionRepository.findAllByUsuarioIdOrderByActivoDescPatenteAsc(usuarioId));
    }

    private Long usuarioId(HttpSession session) {
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }
}
