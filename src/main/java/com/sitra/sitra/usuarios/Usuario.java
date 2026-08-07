package com.sitra.sitra.usuarios;

import jakarta.persistence.*;

@Entity
@Table(name="usuarios")
public class Usuario{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Permite conservar los registros existentes durante la migracion desde username.
    @Column(unique = true, length = 100)
    private String email;

    // Compatibilidad temporal con la columna NOT NULL de instalaciones creadas antes de migrar a email.
    @Column(name = "username", length = 100)
    private String usernameLegacy;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 100)
    private String apellido;


    @Column(nullable = false, length = 50)
    private String rol = "ADMINISTRADOR";

    public Usuario(){}

    public Usuario(String email, String password, String nombre, String apellido, String rol) {
        this.email = email;
        this.usernameLegacy = email;
        this.password = password;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
