# Convenciones del Proyecto

Este documento define las convenciones utilizadas durante el desarrollo de SITRA. Toda nueva funcionalidad debe respetar estas reglas para mantener la consistencia del proyecto.

---

# Arquitectura

Cada módulo funcional debe seguir la siguiente estructura:

- Model
- Repository
- Service
- Controller
- Templates Thymeleaf
- Archivos CSS propios

No deben agregarse nuevas estructuras sin una justificación clara.

---

# Controllers

Los controladores son responsables de:

- Recibir solicitudes HTTP.
- Validar los datos básicos provenientes de formularios.
- Delegar la lógica de negocio a la capa Service.
- Preparar el modelo (`Model`) para las vistas.
- Retornar la vista correspondiente o realizar redirecciones.

Los controladores **no deben contener lógica de negocio compleja**.

---

# Services

La capa Service centraliza las reglas de negocio.

Debe utilizarse para:

- Validaciones de negocio.
- Operaciones que involucren múltiples repositorios.
- Cálculos.
- Procesamiento previo al guardado.

---

# Repositories

Todos los repositorios deben extender `JpaRepository`.

Siempre que sea posible se utilizarán Query Methods de Spring Data JPA.

Las consultas personalizadas mediante `@Query` sólo deben utilizarse cuando los Query Methods no sean suficientes.

---

# Templates

Las vistas se organizan por módulo dentro de `resources/templates`.

Ejemplo:

```
templates/
    clientes/
    proveedores/
```

Cada módulo debe contener únicamente sus propias vistas.

---

# CSS

Cada pantalla posee su propio archivo CSS.

No se deben mezclar estilos entre distintos módulos.

Los estilos compartidos deben ubicarse en archivos comunes.

---

# Convenciones de desarrollo

- Mantener nombres descriptivos.
- Evitar código duplicado.
- Reutilizar componentes existentes.
- Mantener una estructura homogénea entre módulos.
- Documentar cualquier comportamiento complejo.