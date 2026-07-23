package com.sitra.sitra.controller;


import com.sitra.sitra.model.Camion;
import com.sitra.sitra.repository.CamionRepository;
import com.sitra.sitra.service.CamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/camiones")
public class CamionController {
    private final CamionRepository camionRepository;
    private final CamionService camionService;

    @Autowired
    public CamionController(CamionRepository camionRepository, CamionService camionService)
    {
        this.camionRepository = camionRepository;
        this.camionService = camionService;
    }

    //Mostrar lista de camiones
    @GetMapping
    public String listarCamiones(Model model) {
        model.addAttribute("camiones", camionRepository.findAllByOrderByActivoDescPatenteAsc());
        return "camiones/listarCamiones";
    }

    //Mostrar formulario de alta de camiones
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("camion", new Camion());
        return "camiones/formularioCamion";
    }

    //Mostrar formulario de edicion de camion
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model){
        Camion camion = camionRepository.findById(id).orElseThrow();
        model.addAttribute("camion", camion);
        return "camiones/formularioCamion";
    }

    //Procesar guardado
    @PostMapping("/guardar")
    public String guardarCamion(@ModelAttribute Camion camion) {
        camionRepository.save(camion);
        return "redirect:/camiones";
    }

    //Baja logica
    @PostMapping("/eliminar/{id}")
    public String eliminarCamion(@PathVariable Long id) {
        camionRepository.findById(id).ifPresent(camion -> {
            camion.setActivo(false);
            camionRepository.save(camion);
        });
        return "redirect:/camiones";
    }

    //Reactivacion del camion
    @PostMapping("/reactivar/{id}")
    public String reactivarCamion(@PathVariable Long id){
        camionRepository.findById(id).ifPresent(camion -> {
            camion.setActivo(true);
            camionRepository.save(camion);
        });
        return "redirect:/camiones";
    }

    //Ver detalle del camion
    @GetMapping("/detalle/{id}")
    public String verDetalleCamion(@PathVariable Long id, Model model){
        model.addAttribute("camion", camionRepository.findById(id).orElseThrow());
        return "camiones/detalleCamion";
    }
}
