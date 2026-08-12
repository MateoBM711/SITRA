package com.sitra.sitra.choferes;

import com.sitra.sitra.camiones.CamionRepository;
import com.sitra.sitra.viajes.ViajeRepository;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/choferes")
public class ChoferController {
    private final ChoferRepository choferRepository;
    private final CamionRepository camionRepository;
    private final ViajeRepository viajeRepository;

    @Autowired
    public ChoferController(ChoferRepository choferRepository,
                            CamionRepository camionRepository,
                            ViajeRepository viajeRepository) {
        this.choferRepository = choferRepository;
        this.camionRepository = camionRepository;
        this.viajeRepository = viajeRepository;
    }

    //Mostrar lista de choferes
    @GetMapping
    public String listarChoferes(Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        model.addAttribute("camionesPorChofer", camionRepository.findAllByUsuarioIdOrderByActivoDescPatenteAsc(usuarioId).stream()
                .filter(camion -> camion.getChofer() != null)
                .collect(Collectors.toMap(
                        camion -> camion.getChofer().getId(),
                        Function.identity(),
                        (primero, segundo) -> primero)));
        return "choferes/listaChoferes";
    }

    //Mostrar formulario de alta
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("chofer", new Chofer());
        return "choferes/formularioChofer";
    }

    //Mostrar formulario de edicion
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, HttpSession session){
        Chofer chofer = choferRepository.findByIdAndUsuarioId(id, usuarioId(session)).orElseThrow();
        model.addAttribute("chofer", chofer);
        return "choferes/formularioChofer";
    }

    //Procesar guardado
    @PostMapping("/guardar")
    public String procesarGuardado(@ModelAttribute("chofer") Chofer chofer,
                                   BindingResult result, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        String dni = chofer.getDni() == null ? null : chofer.getDni().trim();
        chofer.setDni(dni);

        boolean dniExistente = dni != null && !dni.isEmpty()
                && (chofer.getId() == null
                ? choferRepository.existsByDniAndUsuarioId(dni, usuarioId)
                : choferRepository.existsByDniAndUsuarioIdAndIdNot(dni, usuarioId, chofer.getId()));
        if (dniExistente) {
            result.rejectValue("dni", "chofer.dni.duplicado", "Ya existe un chofer registrado con este DNI.");
            return "choferes/formularioChofer";
        }

        if (chofer.getId() != null && chofer.getId()>0){
            Chofer choferActual = choferRepository.findByIdAndUsuarioId(chofer.getId(), usuarioId).orElseThrow();
            chofer.setActivo(choferActual.isActivo());
            if (chofer.getVencimientoCarnet() == null) {
                chofer.setVencimientoCarnet(choferActual.getVencimientoCarnet());
            }
        } else {
            chofer.setActivo(true);
        }
        chofer.setUsuarioId(usuarioId);
        choferRepository.save(chofer);
        return "redirect:/choferes";
    }

    // Elimina definitivamente al chofer sin actividad; conserva una baja lógica si tiene un camión asignado.
    @PostMapping("/eliminar/{id}")
    public String eliminarChofer(@PathVariable Long id, HttpSession session) {
        Long usuarioId = usuarioId(session);
        choferRepository.findByIdAndUsuarioId(id, usuarioId).ifPresent(chofer -> {
            if (camionRepository.existsByChoferIdAndUsuarioId(id, usuarioId)) {
                chofer.setActivo(false);
                choferRepository.save(chofer);
            } else {
                choferRepository.delete(chofer);
            }
        });
        return "redirect:/choferes";
    }

    //Reactivacion del chofer
    @PostMapping("/reactivar/{id}")
    public String reactivarChofer(@PathVariable Long id, HttpSession session) {
        choferRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(chofer -> {
            chofer.setActivo(true);
            choferRepository.save(chofer);
        });
        return "redirect:/choferes";
    }

    //Ver detalle del chofer
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        Chofer chofer = choferRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow();
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        model.addAttribute("chofer", chofer);
        model.addAttribute("viajesTotales", viajeRepository.countByChoferIdAndUsuarioIdAndActivoTrue(id, usuarioId));
        model.addAttribute("viajesDelMes", viajeRepository.countByChoferIdAndUsuarioIdAndActivoTrueAndFechaBetween(id, usuarioId, inicioMes, hoy));
        return "choferes/detalleChofer";
    }

    private Long usuarioId(HttpSession session) {
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }

}
