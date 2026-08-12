package com.sitra.sitra.camiones;


import com.sitra.sitra.choferes.ChoferRepository;
import com.sitra.sitra.documento.Documento;
import com.sitra.sitra.documento.DocumentoRepository;
import com.sitra.sitra.documento.DocumentoService;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/camiones")
public class CamionController {
    private final CamionRepository camionRepository;
    private final CamionService camionService;
    private final ChoferRepository choferRepository;
    private final DocumentoRepository documentoRepository;
    private final DocumentoService documentoService;

    @Autowired
    public CamionController(CamionRepository camionRepository, CamionService camionService,
                            ChoferRepository choferRepository, DocumentoRepository documentoRepository,
                            DocumentoService documentoService)
    {
        this.camionRepository = camionRepository;
        this.camionService = camionService;
        this.choferRepository = choferRepository;
        this.documentoRepository = documentoRepository;
        this.documentoService = documentoService;
    }

    //Mostrar lista de camiones
    @GetMapping
    public String listarCamiones(Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        model.addAttribute("camiones", camionRepository.findAllByUsuarioIdOrderByActivoDescPatenteAsc(usuarioId));
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        return "camiones/listaCamiones";
    }

    //Mostrar formulario de alta de camiones
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        model.addAttribute("camion", new Camion());
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        cargarVencimientosDocumentos(model, null, usuarioId);
        return "camiones/formularioCamion";
    }

    //Mostrar formulario de edicion de camion
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        Camion camion = camionRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow();
        model.addAttribute("camion", camion);
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        cargarVencimientosDocumentos(model, camion.getId(), usuarioId);
        return "camiones/formularioCamion";
    }

    //Procesar guardado
    @PostMapping("/guardar")
    public String guardarCamion(@ModelAttribute("camion") Camion camion,
                                BindingResult result,
                                Model model,
                                HttpSession session,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimientoVtv,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimientoSeguro,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimientoPatente) {
        Long usuarioId = usuarioId(session);
        if (camion.getId() != null && camion.getId() > 0) {
            Camion camionActual = camionRepository.findByIdAndUsuarioId(camion.getId(), usuarioId).orElseThrow();
            camion.setActivo(camionActual.isActivo());
        } else {
            camion.setActivo(true);
        }
        camion.setUsuarioId(usuarioId);
        if (camion.getChofer() != null && camion.getChofer().getId() != null) {
            camion.setChofer(choferRepository.findByIdAndUsuarioId(camion.getChofer().getId(), usuarioId).orElseThrow());
        }
        try {
            camionService.validarUnicidad(camion, usuarioId);
        } catch (CamionValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) ->
                    result.rejectValue(campo, "duplicado", mensaje));
        }
        if (result.hasErrors()) {
            model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
            model.addAttribute("vencimientoVtv", vencimientoVtv);
            model.addAttribute("vencimientoSeguro", vencimientoSeguro);
            model.addAttribute("vencimientoPatente", vencimientoPatente);
            return "camiones/formularioCamion";
        }
        Camion camionGuardado = camionRepository.save(camion);
        guardarDocumento(camionGuardado, usuarioId, TipoDocumento.VTV, vencimientoVtv);
        guardarDocumento(camionGuardado, usuarioId, TipoDocumento.SEGURO, vencimientoSeguro);
        guardarDocumento(camionGuardado, usuarioId, TipoDocumento.PATENTE, vencimientoPatente);
        return "redirect:/camiones";
    }

    private void cargarVencimientosDocumentos(Model model, Long camionId, Long usuarioId) {
        model.addAttribute("vencimientoVtv", obtenerVencimiento(camionId, usuarioId, TipoDocumento.VTV));
        model.addAttribute("vencimientoSeguro", obtenerVencimiento(camionId, usuarioId, TipoDocumento.SEGURO));
        model.addAttribute("vencimientoPatente", obtenerVencimiento(camionId, usuarioId, TipoDocumento.PATENTE));
    }

    private LocalDate obtenerVencimiento(Long camionId, Long usuarioId, TipoDocumento tipo) {
        if (camionId == null) {
            return null;
        }
        Documento documento = documentoService.buscarActivoPorTipo(camionId, usuarioId, tipo);
        return documento != null ? documento.getFechaVencimiento() : null;
    }

    private void guardarDocumento(Camion camion, Long usuarioId, TipoDocumento tipo, LocalDate vencimiento) {
        Documento documentoActual = documentoService.buscarActivoPorTipo(camion.getId(), usuarioId, tipo);
        if (vencimiento != null && (documentoActual == null || !vencimiento.equals(documentoActual.getFechaVencimiento()))) {
            documentoService.guardarDocumento(camion, usuarioId, new Documento(tipo, vencimiento, camion));
        }
    }

    // Elimina definitivamente al camión sin actividad; conserva una baja lógica si tiene documentos asociados.
    @PostMapping("/eliminar/{id}")
    public String eliminarCamion(@PathVariable Long id, HttpSession session) {
        Long usuarioId = usuarioId(session);
        camionRepository.findByIdAndUsuarioId(id, usuarioId).ifPresent(camion -> {
            if (documentoRepository.existsByCamionIdAndUsuarioId(id, usuarioId)) {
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
    public String reactivarCamion(@PathVariable Long id, HttpSession session){
        camionRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(camion -> {
            camion.setActivo(true);
            camionRepository.save(camion);
        });
        return "redirect:/camiones";
    }

    //Ver detalle del camion
    @GetMapping("/detalle/{id}")
    public String verDetalleCamion(@PathVariable Long id, Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        Camion camion = camionRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow();
        model.addAttribute("camion", camion);
        model.addAttribute("documentos", documentoService.conservarMasRecientesPorTipo(id, usuarioId));
        return "camiones/detalleCamion";
    }

    @PostMapping("/detalle/{camionId}/documentos/{documentoId}/pagar")
    public String registrarPagoDocumento(@PathVariable Long camionId,
                                         @PathVariable Long documentoId,
                                         @RequestParam("fechaVencimiento") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVencimiento,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        boolean actualizado = documentoService.registrarPago(
                documentoId, camionId, usuarioId(session), fechaVencimiento);
        redirectAttributes.addFlashAttribute(
                actualizado ? "mensaje" : "error",
                actualizado ? "Pago registrado y vencimiento actualizado." : "No se encontró el documento.");
        return "redirect:/camiones/detalle/" + camionId;
    }

    private Long usuarioId(HttpSession session) {
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }
}
