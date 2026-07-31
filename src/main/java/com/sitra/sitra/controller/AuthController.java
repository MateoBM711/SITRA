package com.sitra.sitra.controller;

import com.sitra.sitra.service.AuthService;
import com.sitra.sitra.service.exception.UsuarioValidationException;
import com.sitra.sitra.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private static final String USUARIO_SESION = "usuario";
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        return session.getAttribute(USUARIO_SESION) == null ? "auth/login" : "redirect:/clientes";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session, Model model) {
        if (session.getAttribute(USUARIO_SESION) != null) {
            return "redirect:/clientes";
        }

        model.addAttribute("usuario", new Usuario());
        return "auth/singup";
    }

    @PostMapping("/registro/guardar")
    public String registrar(@ModelAttribute("usuario") Usuario usuario, BindingResult result,
                            @RequestParam String confirmarPassword, RedirectAttributes redirectAttributes) {
        try {
            authService.registrar(usuario.getNombre(), usuario.getApellido(), usuario.getEmail(), usuario.getPassword(), confirmarPassword);
        } catch (UsuarioValidationException ex) {
            ex.getErrores().forEach((campo, mensaje) -> result.rejectValue(campo, "registro.invalido", mensaje));
        }

        if (result.hasErrors()) {
            usuario.setPassword(null);
            return "auth/singup";
        }

        redirectAttributes.addFlashAttribute("registroExitoso", "Cuenta creada. Ya podés iniciar sesión.");
        return "redirect:/login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String email, @RequestParam String password,
                                HttpServletRequest request, RedirectAttributes redirectAttributes) {
        return authService.autenticar(email, password)
                .map(usuario -> {
                    HttpSession session = request.getSession();
                    request.changeSessionId();
                    session.setAttribute(USUARIO_SESION, usuario);
                    return "redirect:/clientes";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
                    redirectAttributes.addFlashAttribute("email", email);
                    return "redirect:/login";
                });
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}
