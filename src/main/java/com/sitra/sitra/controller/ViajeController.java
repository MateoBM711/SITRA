package com.sitra.sitra.controller;

import com.sitra.sitra.model.Viaje;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/viajes")
public class ViajeController {
    private final ViajeRepository viajeRepository;
    private final ViajeService viajeService;

    @Autowired
    public ViajeController(ViajeRepository viajeRepository, ViajeService viajeService) {
        this.viajeRepository = viajeRepository;
        this.viajeService = viajeService;
    }

    @GetMapping
    public String listarViajes(Model model){
        model.addAttribute("viajes", viajeRepository.findAllByOrderByFechaDesc());
        return "viajes/lista";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        model.addAttribute("viaje", viajeRepository.findById(id).orElseThrow());
        return "viajes/detalle";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("viaje", new Viaje());
        return "viajes/nuevo";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("viaje", viajeRepository.findById(id).orElseThrow());
        return "viajes/editar";
    }

    @PostMapping("/guardar")
    public String procesarGuardado(@ModelAttribute("viaje") Viaje viaje, Model model){
        viajeService.guardarViaje(viaje);
        return "redirect:/viajes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarViaje(@PathVariable Long id) {
        viajeService.eliminarViaje(id);
        return "redirect:/viajes";
    }

}
