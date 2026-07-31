package com.sitra.sitra.service;

import com.sitra.sitra.model.Usuario;
import com.sitra.sitra.repository.UsuarioRepository;
import com.sitra.sitra.service.exception.UsuarioValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${sitra.auth.admin.email}")
    private String adminEmail;

    @Value("${sitra.auth.admin.password}")
    private String adminPassword;

    @Value("${sitra.auth.admin.nombre}")
    private String adminNombre;

    @Value("${sitra.auth.admin.apellido}")
    private String adminApellido;

    public AuthService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<UsuarioAutenticado> autenticar(String email, String password) {
        if (email == null || password == null || email.isBlank() || password.isBlank()) {
            return Optional.empty();
        }

        return usuarioRepository.findByEmailIgnoreCase(email.trim())
                .filter(usuario -> passwordEncoder.matches(password, usuario.getPassword()))
                .map(usuario -> new UsuarioAutenticado(
                        usuario.getId(), usuario.getEmail(), usuario.getNombre(), usuario.getRol()));
    }

    @Transactional
    public void registrar(String nombre, String apellido, String email, String password, String confirmarPassword) {
        String nombreNormalizado = normalizar(nombre);
        String apellidoNormalizado = normalizar(apellido);
        String emailNormalizado = normalizar(email);
        Map<String, String> errores = validarRegistro(nombreNormalizado, apellidoNormalizado, emailNormalizado, password, confirmarPassword);

        if (!errores.isEmpty()) {
            throw new UsuarioValidationException(errores);
        }

        Usuario usuario = new Usuario(
                emailNormalizado,
                passwordEncoder.encode(password),
                nombreNormalizado,
                apellidoNormalizado,
                "USUARIO"
        );
        usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario crearAdministradorInicialSiNoExiste() {
        return usuarioRepository.findByEmailIgnoreCase(adminEmail)
                .orElseGet(() -> usuarioRepository.save(new Usuario(
                        adminEmail,
                        passwordEncoder.encode(adminPassword),
                        adminNombre,
                        adminApellido,
                        "ADMINISTRADOR"
                )));
    }

    public record UsuarioAutenticado(Long id, String email, String nombre, String rol) {
    }

    private Map<String, String> validarRegistro(String nombre, String apellido, String email, String password, String confirmarPassword) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (nombre == null || nombre.isBlank()) {
            errores.put("nombre", "El nombre es obligatorio.");
        } else if (nombre.length() > 100) {
            errores.put("nombre", "El nombre no puede superar los 100 caracteres.");
        }

        if (apellido == null || apellido.isBlank()) {
            errores.put("apellido", "El apellido es obligatorio.");
        } else if (apellido.length() > 100) {
            errores.put("apellido", "El apellido no puede superar los 100 caracteres.");
        }

        if (email == null || email.isBlank()) {
            errores.put("email", "El email es obligatorio.");
        } else if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            errores.put("email", "Ingresá un email válido.");
        } else if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            errores.put("email", "Ese email ya está registrado.");
        }

        if (password == null || password.length() < 8) {
            errores.put("password", "La contraseña debe tener al menos 8 caracteres.");
        } else if (!password.equals(confirmarPassword)) {
            errores.put("password", "Las contraseñas no coinciden.");
        }
        return errores;
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
