Reglas de Negocio

Este documento reúne las reglas funcionales implementadas actualmente en el sistema.

---

# Baja lógica

Los registros no se eliminan físicamente de la base de datos.

Cuando un usuario elimina un cliente o proveedor:

- Se cambia el campo `activo` a `false`.
- El registro permanece almacenado.
- Los listados únicamente muestran registros activos.

---

# Conservación de datos críticos

Durante la edición de un registro existen campos que no deben modificarse desde el formulario.

Antes de guardar una entidad existente:

1. Se recupera el registro actual desde la base de datos.
2. Se conservan los valores críticos.
3. Se actualizan únicamente los datos permitidos.

Actualmente esto aplica sobre:

Clientes

- activo
- saldoActual

Proveedores

- activo
- saldoActual

---

# Identificación de registros

## Clientes

La clave primaria es un ID numérico autogenerado.

El CUIT debe ser único.

## Proveedores

El CUIT actúa como clave primaria del registro.

No existe un ID numérico adicional.

---

# Saldo total de clientes

El saldo total mostrado en la pantalla de clientes corresponde únicamente a clientes activos.

En caso de que no existan clientes activos, el sistema devuelve cero.