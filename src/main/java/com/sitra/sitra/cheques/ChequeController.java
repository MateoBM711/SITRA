package com.sitra.sitra.cheques;


import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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
       chequeService.actualizarEstadosVencidos();
       List<Cheque> cheques = new ArrayList<>(chequeRepository.findByUsuarioId(usuarioId));
       cheques.sort(Comparator.comparingInt(cheque -> prioridadEstado(cheque.getEstado())));
       BigDecimal saldoTotalCheques = cheques.stream()
               .filter(cheque -> cheque.getEstado() == TipoEstado.DISPONIBLE)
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
        boolean esNuevo = cheque.getId() == null;
        cheque.setUsuarioId(usuarioId);
        if (esNuevo) {
            // El estado de un cheque nuevo no puede ser elegido desde el formulario.
            cheque.setEstado(TipoEstado.DISPONIBLE);
        }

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
        if (!esNuevo) {
            chequeService.actualizarEstadoPorVencimiento(cheque);
        }
        chequeRepository.save(cheque);
        return "redirect:/cheques";
    }

    /**
     * Alta rápida utilizada desde el registro de movimientos de clientes.
     * El cheque se crea disponible para poder asociarlo inmediatamente al cobro.
     */
    @PostMapping("/api")
    @ResponseBody
    public ChequeResponse guardarChequeDesdeMovimiento(@RequestParam String numero,
                                                       @RequestParam TipoCheque tipoCheque,
                                                       @RequestParam String banco,
                                                       @RequestParam BigDecimal importe,
                                                       @RequestParam LocalDate fechaEmision,
                                                       @RequestParam LocalDate fechaVencimiento,
                                                       @RequestParam(required = false) String librador,
                                                       @RequestParam(required = false) String beneficiario,
                                                       HttpSession session) {
        if (!numero.trim().matches("\\d{1,8}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de cheque debe contener entre 1 y 8 dígitos.");
        }
        if (banco.isBlank() || importe.signum() <= 0 || fechaVencimiento.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completá los datos del cheque con valores válidos.");
        }

        Long usuarioId = usuarioId(session);
        Cheque cheque = new Cheque(numero, tipoCheque, banco, fechaEmision, fechaVencimiento,
                importe, TipoEstado.DISPONIBLE, librador, beneficiario);
        cheque.setUsuarioId(usuarioId);
        try {
            chequeService.validarUnicidad(cheque, usuarioId);
        } catch (ChequeValidationException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getErrores().get("numero"));
        }
        chequeRepository.save(cheque);
        return new ChequeResponse(cheque.getId(), cheque.getNumero(), cheque.getBanco(), cheque.getImporte());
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

    private Long usuarioId(HttpSession session){
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }

    private int prioridadEstado(TipoEstado estado) {
        return switch (estado) {
            case DISPONIBLE -> 1;
            case ENDOSADO, ENTREGADO, DEPOSITADO, COBRADO -> 2;
            case ANULADO -> 3;
            case VENCIDO -> 4;
        };
    }

    public record ChequeResponse(Long id, String numero, String banco, BigDecimal importe) {
    }
}
