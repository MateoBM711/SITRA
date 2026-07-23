# Módulo Clientes

Ruta base:

```text
/clientes
```

---

# Funcionalidades

- Listado de clientes activos.
- Alta de clientes.
- Edición de clientes.
- Baja lógica.
- Visualización del saldo total.
- Consulta del detalle de un cliente.
- Visualización del historial de movimientos de la cuenta corriente.
- Registro de movimientos de cuenta corriente.

---

# Endpoints

| Método | Ruta | Descripción |
| ------ | --------------------------- | -------------------------------- |
| GET | /clientes | Lista los clientes |
| GET | /clientes/nuevo | Muestra el formulario de alta |
| GET | /clientes/editar/{id} | Muestra el formulario de edición |
| GET | /clientes/detalle/{id} | Muestra el detalle completo del cliente |
| POST | /clientes/guardar | Guarda un cliente |
| POST | /clientes/eliminar/{id} | Realiza la baja lógica |

---

# Flujo de guardado

1. Se recibe el formulario.
2. Se construye el objeto `Cliente`.
3. Si es una edición:
   - Se recupera el registro actual.
   - Se conservan los campos protegidos.
4. Se guarda la información.
5. Se redirecciona al listado.

---

# Detalle de Cliente

Ruta:

```text
/clientes/detalle/{id}
```

---

## Información mostrada

La pantalla organiza la información del cliente en diferentes secciones.

### Datos generales

Se muestran los datos identificatorios del cliente:

- Razón Social.
- CUIT.
- Tipo de Responsabilidad AFIP.

### Contacto

Se visualizan los datos de contacto registrados.

- Teléfono.
- Email.

### Ubicación

Se muestran los datos del domicilio del cliente.

- Dirección.
- Ciudad.
- Provincia.
- País.
- Código Postal.

### Cuenta corriente

Contiene la información financiera del cliente.

Campos mostrados:

- Saldo actual.
- Estado (Activo/Inactivo).

Acciones disponibles:

- Editar cliente.
- Registrar un movimiento de cuenta corriente.

El saldo se representa visualmente según su estado:

- Saldo positivo → Se muestra como saldo a favor.
- Saldo negativo → Se muestra como saldo deudor.
- Saldo cero → Se muestra con estilo neutro.

---

## Historial de movimientos

La parte inferior de la pantalla contiene el historial de movimientos de la cuenta corriente.

Cada registro muestra la siguiente información:

| Campo | Descripción |
|--------|-------------|
| Fecha | Fecha del movimiento |
| Tipo | Tipo de operación realizada |
| Comprobante | Número de factura o recibo asociado |
| Monto | Importe del movimiento |
| Saldo | Saldo resultante luego de aplicar el movimiento |

Los movimientos pueden corresponder a:

- Factura de venta.
- Cobro parcial.
- Cobro total.

---

## Registro de movimientos

Desde la sección **Cuenta corriente** se puede registrar un nuevo movimiento mediante un modal.

### Tipos de movimiento

- Cobro parcial.
- Factura de venta.
- Cobro total.

### Datos solicitados

#### Obligatorios

- Monto.

#### Adicionales para facturas

Cuando el tipo de movimiento es **Factura de venta**, se solicitan además:

- Tipo de factura (A, B o C).
- Número de factura (opcional).

Acciones disponibles:

- Registrar movimiento.
- Cancelar.

---

## Flujo de consulta

1. Se recibe el identificador del cliente.
2. Se obtiene la información completa del cliente.
3. Se recupera el saldo actual de la cuenta corriente.
4. Se consulta el historial de movimientos.
5. Se renderiza la vista con toda la información.

---

## Flujo de registro de movimientos

1. El usuario presiona el botón **Cargar saldo**.
2. Se abre el modal de registro.
3. Se selecciona el tipo de movimiento.
4. Se ingresa el monto.
5. Si corresponde a una factura de venta, se solicitan los datos adicionales.
6. Se registra el movimiento.
7. Se actualizan el saldo y el historial de movimientos.

---

# Particularidades

- El listado sólo muestra clientes activos.
- El saldo total se calcula mediante una consulta específica del repositorio.
- El nombre del cliente se muestra como título principal de la pantalla de detalle.
- El saldo actual se visualiza tanto en el encabezado como en la sección de cuenta corriente.
- El estilo del saldo cambia automáticamente según sea positivo, negativo o cero.
- El historial de movimientos permite visualizar la evolución de la cuenta corriente del cliente.
- Desde la pantalla de detalle es posible acceder directamente a la edición del cliente o regresar al listado.

