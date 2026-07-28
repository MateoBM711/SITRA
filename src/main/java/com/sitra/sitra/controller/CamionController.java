package com.sitra.sitra.controller;


import com.sitra.sitra.model.Camion;
import com.sitra.sitra.repository.CamionRepository;
import com.sitra.sitra.repository.ChoferRepository;
import com.sitra.sitra.repository.DocumentoRepository;
import com.sitra.sitra.service.CamionService;
import com.sitra.sitra.service.exception.CamionValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/camiones")
public class CamionController {
    private final CamionRepository camionRepository;
    private final CamionService camionService;
    private final ChoferRepository choferRepository;
    private final DocumentoRepository documentoRepository;

    @Autowired
    public CamionController(CamionRepository camionRepository, CamionService camionService,
                            ChoferRepository choferRepository, DocumentoRepository documentoRepository)
    {
        this.camionRepository = camionRepository;
        this.camionService = camionService;
        this.choferRepository = choferRepository;
        this.documentoRepository = documentoRepository;
    }

    //Mostrar lista de camiones
    @GetMapping
    public String listarCamiones(Model model) {
        model.addAttribute("camiones", camionRepository.findAllByOrderByActivoDescPatenteAsc());
        model.addAttribute("choferes", choferRepository.findAllByOrderByActivoDescNombreAsc());
        return "camiones/listaCamiones";
    }

    //Mostrar formulario de alta de camiones
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("camion", new Camion());
        model.addAttribute("choferes", choferRepository.findAllByOrderByActivoDescNombreAsc());
        return "camiones/formularioCamion";
    }

    //Mostrar formulario de edicion de camion
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model){
        Camion camion = camionRepository.findById(id).orElseThrow();
        model.addAttribute("camion", camion);
        model.addAttribute("choferes", choferRepository.findAllByOrderByActivoDescNombreAsc());
        return "camiones/formularioCamion";
    }

    //Procesar guardado
    @PostMapping("/guardar")
    public String guardarCamion(@ModelAttribute("camion") Camion camion,
                                BindingResult result,
                                Model model) {
        if (camion.getId() != null && camion.getId() > 0) {
            camionRepository.findById(camion.getId()).ifPresent(camionActual -> {
                camion.setActivo(camionActual.isActivo());
            });
        } else {
            camion.setActivo(true);
        }
        try {
            camionService.validarUnicidad(camion);
        } catch (CamionValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) ->
                    result.rejectValue(campo, "duplicado", mensaje));
        }
        if (result.hasErrors()) {
            model.addAttribute("choferes", choferRepository.findAllByOrderByActivoDescNombreAsc());
            return "camiones/formularioCamion";
        }
        camionRepository.save(camion);
        return "redirect:/camiones";
    }

    // Elimina definitivamente al camión sin actividad; conserva una baja lógica si tiene documentos asociados.
    @PostMapping("/eliminar/{id}")
    public String eliminarCamion(@PathVariable Long id) {
        camionRepository.findById(id).ifPresent(camion -> {
            if (documentoRepository.existsByCamionId(id)) {
                camion.setActivo(false);
                camionRepository.save(camion);
            } else {
                camionRepository.delete(camion);
            }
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
