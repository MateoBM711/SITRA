# Arquitectura del Sistema

## Descripción General

SITRA es una aplicación web desarrollada con **Spring Boot** que implementa una arquitectura **MVC (Model-View-Controller)** organizada en capas. Esta separación de responsabilidades facilita el mantenimiento, la escalabilidad y la reutilización del código.

La aplicación utiliza **Spring Data JPA** para la persistencia de datos, **Hibernate** como implementación JPA y **Thymeleaf** como motor de plantillas para la generación de las vistas.

---

## Tecnologías principales

### Backend

- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate

### Frontend

- Thymeleaf
- HTML5
- CSS3

### Persistencia

- Base de datos relacional
- JPA / Hibernate

---

# Arquitectura por capas

La aplicación está organizada en las siguientes capas:

```
Usuario
    │
    ▼
Controller
    │
    ▼
Service
    │
    ▼
Repository
    │
    ▼
Base de Datos

Model (Entidades)
        ▲
        └──────── Utilizado por todas las capas
```

Cada capa posee una responsabilidad específica y sólo interactúa con la inmediatamente inferior.

---

## Model

Corresponde al modelo de dominio de la aplicación.

Está compuesto por:

- Entidades JPA (`@Entity`)
- Enumeraciones (`enum`)
- Objetos que representan la estructura de la base de datos

Las entidades contienen únicamente los datos del dominio y no implementan lógica de negocio.

Ejemplos:

- Cliente
- Proveedor
- TipoResponsabilidadAfip

---

## Repository

La capa Repository es responsable del acceso a los datos.

Todas las interfaces extienden de `JpaRepository`, aprovechando las funcionalidades provistas por Spring Data JPA para realizar operaciones CRUD y consultas personalizadas.

Responsabilidades:

- Consultar registros
- Guardar entidades
- Actualizar información
- Ejecutar consultas personalizadas
- Abstraer el acceso a la base de datos

Ejemplos:

- ClienteRepository
- ProveedorRepository

---

## Service

La capa Service implementa la lógica de negocio de la aplicación.

Actúa como intermediaria entre los controladores y los repositorios.

Responsabilidades:

- Aplicar reglas de negocio
- Validar datos
- Coordinar operaciones entre múltiples repositorios
- Evitar que los controladores contengan lógica compleja

Ejemplos:

- ClienteService
- ProveedorService

---

## Controller

Los controladores gestionan las solicitudes HTTP realizadas por el usuario.

Cada controlador se encuentra asociado a un módulo funcional del sistema y es responsable de:

- Recibir peticiones HTTP
- Obtener o validar datos enviados desde los formularios
- Invocar la capa Service
- Preparar el modelo (`Model`)
- Retornar la vista Thymeleaf correspondiente
- Gestionar redirecciones

Ejemplos:

- ClienteController
- ProveedorController

---

# Flujo de una petición

El siguiente diagrama representa el flujo habitual de una solicitud dentro del sistema.

```
Usuario

↓

Formulario HTML (Thymeleaf)

↓

HTTP Request

↓

Controller

↓

Service

↓

Repository

↓

Base de Datos

↓

Repository

↓

Service

↓

Controller

↓

Vista Thymeleaf

↓

Respuesta al usuario
```

---

## Ejemplo: Alta de un Cliente

Cuando un usuario registra un nuevo cliente, el flujo es el siguiente:

1. El usuario completa el formulario de alta.
2. El navegador envía una solicitud `POST /clientes/guardar`.
3. `ClienteController` recibe la petición mediante `@PostMapping`.
4. Spring construye automáticamente un objeto `Cliente` utilizando `@ModelAttribute`.
5. El controlador delega el procesamiento a la capa correspondiente.
6. El repositorio persiste la entidad mediante `save()`.
7. Finalizada la operación, el controlador responde con un `redirect:/clientes`.
8. El navegador realiza una nueva petición `GET /clientes`.
9. Se muestra la lista actualizada de clientes.

Este flujo implementa el patrón **Post/Redirect/Get (PRG)**, evitando el reenvío accidental del formulario cuando el usuario actualiza la página.

---

# Organización del código

La estructura principal del proyecto es la siguiente:

```
src/
└── main/
    ├── java/
    │   └── com.sitra.sitra/
    │       ├── controller/
    │       ├── model/
    │       ├── repository/
    │       ├── service/
    │       └── SitraApplication.java
    │
    └── resources/
        ├── templates/
        ├── static/
        └── application.properties
```

Cada nueva funcionalidad debe respetar esta organización para mantener la consistencia del proyecto.

---

# Principios de diseño

Durante el desarrollo del proyecto se siguen las siguientes reglas:

- Separar claramente las responsabilidades de cada capa.
- Evitar lógica de negocio dentro de los controladores.
- Centralizar el acceso a datos en los repositorios.
- Reutilizar la capa Service para implementar reglas de negocio.
- Mantener una estructura homogénea entre los distintos módulos.
- Favorecer la reutilización de componentes y vistas compartidas.