package com.sitra.sitra.controller;

import com.sitra.sitra.model.Chofer;
import com.sitra.sitra.repository.CamionRepository;
import com.sitra.sitra.repository.ChoferRepository;
import com.sitra.sitra.service.ChoferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/choferes")
public class ChoferController {
    private final ChoferRepository choferRepository;
    private final CamionRepository camionRepository;
    private final ChoferService choferService;

    @Autowired
    public ChoferController(ChoferRepository choferRepository,
                            CamionRepository camionRepository,
                            ChoferService choferService) {
        this.choferRepository = choferRepository;
        this.camionRepository = camionRepository;
        this.choferService = choferService;
    }

    //Mostrar lista de choferes
    @GetMapping
    public String listarChoferes(Model model) {
        model.addAttribute("choferes", choferRepository.findAllByOrderByActivoDescNombreAsc());
        model.addAttribute("camionesPorChofer", camionRepository.findAll().stream()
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
    public String mostrarFormularioEditar(@PathVariable Long id, Model model){
        Chofer chofer = choferRepository.findById(id).orElseThrow();
        model.addAttribute("chofer", chofer);
        return "choferes/formularioChofer";
    }

    //Procesar guardado
    @PostMapping("/guardar")
    public String procesarGuardado(@ModelAttribute("chofer") Chofer chofer,
                                   BindingResult result, Model model) {
        String dni = chofer.getDni() == null ? null : chofer.getDni().trim();
        chofer.setDni(dni);

        boolean dniExistente = dni != null && !dni.isEmpty()
                && (chofer.getId() == null
                ? choferRepository.existsByDni(dni)
                : choferRepository.existsByDniAndIdNot(dni, chofer.getId()));
        if (dniExistente) {
            result.rejectValue("dni", "chofer.dni.duplicado", "Ya existe un chofer registrado con este DNI.");
            return "choferes/formularioChofer";
        }

        if (chofer.getId() != null && chofer.getId()>0){
            choferRepository.findById(chofer.getId()).ifPresent(choferActual ->{
                chofer.setActivo(choferActual.isActivo());
            });
        } else {
            chofer.setActivo(true);
        }
        choferRepository.save(chofer);
        return "redirect:/choferes";
    }

    // Elimina definitivamente al chofer sin actividad; conserva una baja lógica si tiene un camión asignado.
    @PostMapping("/eliminar/{id}")
    public String eliminarChofer(@PathVariable Long id) {
        choferRepository.findById(id).ifPresent(chofer -> {
            if (camionRepository.existsByChoferId(id)) {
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
    public String reactivarChofer(@PathVariable Long id) {
        choferRepository.findById(id).ifPresent(chofer -> {
            chofer.setActivo(true);
            choferRepository.save(chofer);
        });
        return "redirect:/choferes";
    }

    //Ver detalle del chofer
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model){
        model.addAttribute("chofer", choferRepository.findById(id).orElseThrow());
        return "choferes/detalleChofer";
    }

    //TODO movimientos
}
