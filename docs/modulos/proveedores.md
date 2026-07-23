# Módulo Proveedores

Ruta base:


/proveedores


---

# Descripción

El módulo **Proveedores** permite administrar los proveedores registrados dentro del sistema.

Incluye operaciones de gestión completa sobre proveedores, permitiendo consultar el listado, registrar nuevos proveedores, modificar información existente, realizar bajas lógicas y visualizar el detalle completo de cada proveedor.

Cada proveedor se identifica mediante su **CUIT**, utilizado como clave principal para las operaciones del módulo.

---

# Funcionalidades

## Gestión de proveedores

- Listado de proveedores registrados.
- Alta de nuevos proveedores.
- Edición de información del proveedor.
- Baja lógica de proveedores.
- Visualización del detalle completo del proveedor.
- Consulta del saldo actual.
- Visualización del límite de saldo asignado.
- Gestión del estado activo/inactivo.
- Cancelación de deuda pendiente con el proveedor.

---

# Endpoints

| Método | Ruta                              | Descripción                              |
| ------ | --------------------------------- | ---------------------------------------- |
| GET    | `/proveedores`                    | Lista los proveedores registrados        |
| GET    | `/proveedores/nuevo`              | Muestra formulario de alta               |
| GET    | `/proveedores/editar/{cuit}`      | Muestra formulario de edición            |
| POST   | `/proveedores/guardar`            | Guarda o actualiza un proveedor          |
| POST   | `/proveedores/eliminar/{cuit}`    | Realiza baja lógica del proveedor        |
| POST   | `/proveedores/saldar/{cuit}`      | Saldar deuda pendiente del proveedor     |

---

# Pantalla: Detalle de Proveedor

Ruta:


/proveedores/detalle/{cuit}


## Descripción

La pantalla de detalle permite consultar toda la información asociada a un proveedor seleccionado.

La vista muestra:

- Datos generales.
- Información de contacto.
- Ubicación.
- Estado financiero.
- Estado actual del proveedor.
- Acciones disponibles.

---

# Estructura de la pantalla

## Encabezado

Muestra la información principal del proveedor:

- Razón social.
- Descripción del detalle.
- Saldo actual del proveedor.

Ejemplo:


Proveedor S.A.

Detalle completo del proveedor registrado en el sistema.

Saldo Actual: $ 0,00


---

# Estado del proveedor

El sistema muestra un indicador visual según el estado actual:

| Estado | Badge |
| ------ | ----- |
| Activo | Verde |
| Inactivo | Rojo |

El estado se determina mediante el atributo:


proveedor.activo


---

# Acciones disponibles

## Editar proveedor

Permite acceder al formulario de edición utilizando el CUIT como identificador.

Ruta:


GET /proveedores/editar/{cuit}


---

## Volver al listado

Permite regresar al listado general de proveedores.

Ruta:


GET /proveedores


---

## Saldar deuda

Permite cancelar el saldo pendiente del proveedor.

Ruta:


POST /proveedores/saldar/{cuit}


Antes de ejecutar la operación se solicita confirmación al usuario.

Mensaje mostrado:


¿Confirmás que deseas saldar la deuda con este proveedor?
El saldo actual pasará a $ 0,00.


Al confirmar:

- Se envía el formulario.
- El saldo actual del proveedor queda establecido en `$ 0,00`.

---

# Secciones de información

La pantalla organiza la información del proveedor en cuatro bloques principales.

---

## Datos generales

Contiene información básica del proveedor.

| Campo | Descripción |
| ----- | ----------- |
| Razón Social | Nombre legal del proveedor |
| CUIT | Identificador fiscal del proveedor |

---

## Contacto

Información para comunicarse con el proveedor.

| Campo | Descripción |
| ----- | ----------- |
| Teléfono | Número telefónico registrado |
| Email | Correo electrónico registrado |

Si el dato no existe se muestra:


---

## Ubicación

Información geográfica del proveedor.

| Campo | Descripción |
| ----- | ----------- |
| Dirección | Domicilio registrado |
| Ciudad | Ciudad del proveedor |
| Provincia | Provincia correspondiente |
| País | País registrado |
| Código Postal | Código postal |

Los campos opcionales muestran:


cuando no poseen información.

---

## Estado financiero

Información relacionada con la situación económica del proveedor.

| Campo | Descripción |
| ----- | ----------- |
| Saldo Actual | Deuda actual pendiente con el proveedor |
| Saldo Límite | Límite máximo permitido |
| Estado | Estado activo/inactivo |

---

# Modelo de datos utilizado

Objeto principal de la vista:


proveedor


---

## Campos utilizados

| Campo | Uso |
| ----- | --- |
| razonSocial | Nombre comercial/legal |
| cuit | Identificador único |
| telefono | Teléfono de contacto |
| email | Email del proveedor |
| direccion | Dirección física |
| ciudad | Ciudad |
| provincia | Provincia |
| pais | País |
| codigoPostal | Código postal |
| saldoActual | Saldo pendiente actual |
| saldoLimite | Límite financiero |
| activo | Estado del proveedor |

---

# Consideraciones técnicas

## Identificación

La clave primaria utilizada en todas las operaciones es:


CUIT


Todas las rutas que modifican o consultan un proveedor utilizan este identificador.

Ejemplo:


/proveedores/editar/20304050607


---

## Baja lógica

La eliminación de proveedores no elimina físicamente el registro.

El sistema modifica su estado:


activo = false


permitiendo conservar el historial del proveedor.

---

## Seguridad

Las operaciones POST utilizan protección CSRF mediante token generado por Spring Security.

Ejemplo:

```html
<input type="hidden"
       th:name="${_csrf.parameterName}"
       th:value="${_csrf.token}" />
Integración con otros módulos

El flujo de trabajo del módulo Proveedores mantiene la misma estructura utilizada en el módulo Clientes:

Listado.
Alta.
Edición.
Detalle.
Baja lógica.
Gestión de saldo.

La navegación y comportamiento son equivalentes para mantener una experiencia uniforme dentro del sistema.