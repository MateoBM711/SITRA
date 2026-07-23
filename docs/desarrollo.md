# Desarrollo de Nuevos Módulos

Este documento describe la estructura recomendada para incorporar nuevas funcionalidades al sistema.

---

# Estructura mínima

Todo nuevo módulo debe incluir:

- Entity
- Repository
- Service
- Controller
- Templates
- CSS

---

# Flujo recomendado

1. Crear la entidad.
2. Crear el repositorio.
3. Implementar el servicio.
4. Crear el controlador.
5. Crear las vistas Thymeleaf.
6. Agregar los estilos.
7. Incorporar la opción al menú de navegación.
8. Actualizar la documentación correspondiente.

---

# Reutilización

Siempre que sea posible, utilizar como referencia los módulos existentes:

- Clientes
- Proveedores

Estos módulos representan el estándar actual del proyecto.

---

# Buenas prácticas

- No duplicar código.
- Reutilizar componentes existentes.
- Mantener la misma estructura de carpetas.
- Mantener la consistencia visual.