# Cliente

Representa un cliente de la organización.

---

# Identificación

- Clave primaria numérica.
- Generación automática mediante `GenerationType.IDENTITY`.

---

# Restricciones

- El CUIT debe ser único.

---

# Estado

Todo cliente nuevo se crea con:

- activo = true
- saldoActual = 0

---

# Responsabilidad ante AFIP

El tipo de responsabilidad se almacena mediante el enum `TipoResponsabilidadAfip`.

La persistencia se realiza utilizando `EnumType.STRING`.