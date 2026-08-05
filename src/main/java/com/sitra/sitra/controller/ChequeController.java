package com.sitra.sitra.controller;


import com.sitra.sitra.model.Cheque;
import com.sitra.sitra.model.TipoEstado;
import com.sitra.sitra.repository.ChequeRepository;
import com.sitra.sitra.service.AuthService;
import com.sitra.sitra.service.ChequeService;
import com.sitra.sitra.service.exception.ChequeValidationException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/cheques")
public class ChequeController {
    private final ChequeRepository chequeRepository;
    private final ChequeService chequeService;

    @Autowired
    public ChequeController(ChequeRepository chequeRepository, ChequeService chequeService) {
        this.chequeRepository = chequeRepository;
        this.chequeService = chequeService;
    }

    //lista de cheques del usuario
    @GetMapping
    public String listarCheques(Model model, HttpSession session){
       Long usuarioId = usuarioId(session);
       List<Cheque> cheques = chequeRepository.findByUsuarioId(usuarioId);
       BigDecimal saldoTotalCheques = cheques.stream()
               .filter(cheque -> cheque.getEstado() != TipoEstado.ANULADO)
               .map(Cheque::getImporte)
               .filter(importe -> importe != null)
               .reduce(BigDecimal.ZERO, BigDecimal::add);
       model.addAttribute("cheques", cheques);
       model.addAttribute("saldoTotalCheques", saldoTotalCheques);
       return "cheques/listaCheques";
    }

    //Mostrar formulario de alta de cheques
    @GetMapping("/nuevo")
    public String msotrarFormularioNuevo(Model model){
        model.addAttribute("cheque", new Cheque());
        return "cheques/formularioCheque";
    }

    //Mostrar formulario de edicion de cheque
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model, HttpSession session){
        Cheque cheque = chequeRepository.findByIdAndUsuarioId(id, usuarioId(session)).orElseThrow();
        model.addAttribute("cheque", cheque);
        return "cheques/formularioCheque";
    }

    //Procesar el guardado
    @PostMapping("/guardar")
    public String guardarCheque(@ModelAttribute("cheque") Cheque cheque,
                                BindingResult result,
                                Model model,
                                HttpSession session) {
        Long usuarioId = usuarioId(session);
        cheque.setUsuarioId(usuarioId);

        String numero = cheque.getNumero();
        if (numero != null && !numero.isBlank() && !numero.trim().matches("\\d{1,8}")) {
            result.rejectValue("numero", "numero.invalido", "El número de cheque debe contener entre 1 y 8 dígitos.");
        }

        try{
            chequeService.validarUnicidad(cheque, usuarioId);
        } catch (ChequeValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) ->
                    result.rejectValue(campo, "duplicado", mensaje));
        }
        if (result.hasErrors()) {
            return "cheques/formularioCheque";
        }
        chequeRepository.save(cheque);
        return "redirect:/cheques";
    }

    //Baja logica de los cheques
    @PostMapping("/eliminar/{id}")
    public String eliminarCheque(@PathVariable Long id, HttpSession session) {
        chequeRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(cheque -> {
            cheque.setEstado(TipoEstado.ANULADO);
            chequeRepository.save(cheque);
        });
        return "redirect:/cheques";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model, HttpSession session) {
        Long usuariId = usuarioId(session);
        Cheque cheque = chequeRepository.findByIdAndUsuarioId(id, usuariId).orElseThrow();
        model.addAttribute("cheque", cheque);
        return "cheques/detalleCheque";
    }

    private Long usuarioId(HttpSession session){
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }
}
