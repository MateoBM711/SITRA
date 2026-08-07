package com.sitra.sitra.dashboard;

import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private static final String USUARIO_SESION = "usuario";

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/", "/dashboard"})
    public String mostrarDashboard(Model model, HttpSession session) {
        Object usuarioEnSesion = session.getAttribute(USUARIO_SESION);
        if (!(usuarioEnSesion instanceof AuthService.UsuarioAutenticado usuario)) {
            return "redirect:/login";
        }

        model.addAttribute("dashboard", dashboardService.obtenerResumen(usuario.id()));
        return "dashboard/home";
    }
}
