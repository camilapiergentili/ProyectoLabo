# Documentación API - Sistema Bancario

## Información General

| Campo | Detalle |
|---|---|
| Base URL | `http://localhost:8080` |
| Formato | JSON |
| Versión | 1.0 |

---

## Índice

1. [Clientes](#clientes)
2. [Cuentas](#cuentas)
3. [Transferencias](#transferencias)
4. [Códigos de Error](#códigos-de-error)

---

## Clientes

### Crear Cliente
**POST** `/cliente/alta`

Registra un nuevo cliente en el sistema. El cliente debe ser mayor de 18 años.

**Request Body**
```json
{
  "dni": 12345678,
  "nombre": "Juan",
  "apellido": "Perez",
  "fechaNacimiento": "1990-05-15",
  "tipoPersona": "F",
  "banco": "Banco Nacion"
}
```

| Campo | Tipo | Requerido | Descripción |
|---|---|---|---|
| dni | long | ✅ | 7 u 8 dígitos |
| nombre | String | ✅ | Mínimo 3 caracteres, solo letras |
| apellido | String | ✅ | Mínimo 3 caracteres, solo letras |
| fechaNacimiento | String | ✅ | Formato `yyyy-MM-dd` |
| tipoPersona | String | ✅ | `"F"` (física) o `"J"` (jurídica) |
| banco | String | ✅ | Mínimo 4 caracteres, solo letras |

**Respuestas**

| Código | Descripción |
|---|---|
| `201 Created` | Cliente creado exitosamente |
| `400 Bad Request` | Datos inválidos o cliente menor de edad |
| `409 Conflict` | Ya existe un cliente con ese DNI |

**Ejemplo respuesta exitosa**
```
"Cliente creado con éxito"
```

---

### Buscar Cliente por DNI
**GET** `/cliente/{dni}`

Retorna los datos del cliente junto con sus cuentas asociadas.

**Path Parameter**

| Parámetro | Tipo | Descripción |
|---|---|---|
| dni | long | DNI del cliente (7 u 8 dígitos) |

**Respuestas**

| Código | Descripción |
|---|---|
| `200 OK` | Cliente encontrado |
| `400 Bad Request` | DNI con formato inválido |
| `404 Not Found` | No existe cliente con ese DNI |

**Ejemplo respuesta exitosa**
```json
{
  "dni": 12345678,
  "nombre": "Juan",
  "apellido": "Perez",
  "fechaNacimiento": "1990-05-15",
  "fechaAltaCliente": "2024-01-10",
  "tipoPersona": "F",
  "banco": "Banco Nacion",
  "cuentasDelCliente": []
}
```

---

### Actualizar Cliente
**PUT** `/cliente/update/{dni}`

Actualiza los datos de un cliente existente. Si el cliente tiene cuentas, se actualiza el titular en todas ellas.

**Path Parameter**

| Parámetro | Tipo | Descripción |
|---|---|---|
| dni | long | DNI actual del cliente |

**Request Body**
```json
{
  "dni": 12345678,
  "nombre": "Juan",
  "apellido": "Gonzalez",
  "fechaNacimiento": "1990-05-15",
  "tipoPersona": "F",
  "banco": "Banco Provincia"
}
```

**Respuestas**

| Código | Descripción |
|---|---|
| `200 OK` | Cliente actualizado exitosamente |
| `400 Bad Request` | Datos inválidos o cliente menor de edad |
| `404 Not Found` | No existe cliente con ese DNI |

---

## Cuentas

### Crear Cuenta
**POST** `/cuenta/agregar`

Crea una nueva cuenta asociada a un cliente existente. Un cliente no puede tener dos cuentas del mismo tipo y moneda.

**Cuentas soportadas**

| Tipo | Moneda |
|---|---|
| Caja de Ahorro (`CA`) | Pesos (`pesos`) |
| Caja de Ahorro (`CA`) | Dólares (`dolares`) |
| Cuenta Corriente (`CC`) | Pesos (`pesos`) |

> ⚠️ Cuenta Corriente en dólares **no está soportada**.

**Request Body**
```json
{
  "dniTitular": 12345678,
  "tipoCuenta": "CA",
  "tipoMoneda": "pesos"
}
```

| Campo | Tipo | Requerido | Descripción |
|---|---|---|---|
| dniTitular | long | ✅ | DNI del cliente titular |
| tipoCuenta | String | ✅ | `"CA"` o `"CC"` |
| tipoMoneda | String | ✅ | `"pesos"` o `"dolares"` |

**Respuestas**

| Código | Descripción |
|---|---|
| `201 Created` | Cuenta creada exitosamente |
| `400 Bad Request` | DNI inválido o tipo de cuenta no soportada |
| `404 Not Found` | No existe cliente con ese DNI |
| `409 Conflict` | El cliente ya tiene una cuenta de ese tipo y moneda |

---

### Listar Cuentas de un Cliente
**GET** `/cuenta/all/{dniTitular}`

Retorna todas las cuentas asociadas a un cliente.

**Path Parameter**

| Parámetro | Tipo | Descripción |
|---|---|---|
| dniTitular | long | DNI del cliente titular |

**Respuestas**

| Código | Descripción |
|---|---|
| `200 OK` | Lista de cuentas |
| `404 Not Found` | El cliente no tiene cuentas |

**Ejemplo respuesta exitosa**
```json
[
  {
    "numeroCuenta": 1234567890123456789,
    "saldo": 50000.0,
    "fechaAltaCuenta": "2024-01-10",
    "tipoMoneda": "ARS",
    "tipoCuenta": "CAJA_AHORRO",
    "movimientosCuenta": []
  }
]
```

---

### Buscar Cuenta por Número
**GET** `/cuenta/{nroCuenta}`

Retorna los datos de una cuenta junto con su historial de movimientos.

**Path Parameter**

| Parámetro | Tipo | Descripción |
|---|---|---|
| nroCuenta | long | Número de cuenta (19 dígitos) |

**Respuestas**

| Código | Descripción |
|---|---|
| `200 OK` | Cuenta encontrada |
| `400 Bad Request` | Número de cuenta con formato inválido |
| `404 Not Found` | No existe cuenta con ese número |

---

## Transferencias

### Realizar Transferencia
**POST** `/transferencia/realizar`

Realiza una transferencia entre dos cuentas. Si la cuenta destino no existe en el banco, se realiza a través del servicio externo **Banelco**.

**Reglas de negocio**
- La moneda del DTO debe coincidir con la moneda de la cuenta origen.
- Si ambas cuentas existen en el banco, deben tener la misma moneda.
- Se aplica un **cargo del 2%** en transferencias en pesos que superen **$1.000.000**.
- Se aplica un **cargo del 0.5%** en transferencias en dólares que superen **U$S 5.000**.
- El cargo se descuenta de la cuenta origen y no se acredita en la cuenta destino.
- En transferencias externas (Banelco), solo se debita la cuenta origen.

**Request Body**
```json
{
  "cuentaOrigen": 1234567890123456789,
  "cuentaDestino": 9876543210987654321,
  "monto": 5678.91,
  "moneda": "dolares"
}
```

| Campo | Tipo | Requerido | Descripción |
|---|---|---|---|
| cuentaOrigen | long | ✅ | Número de cuenta origen (19 dígitos) |
| cuentaDestino | long | ✅ | Número de cuenta destino (19 dígitos) |
| monto | double | ✅ | Monto a transferir (mayor a 0) |
| moneda | String | ✅ | `"pesos"` o `"dolares"` |

**Respuestas**

| Código | Descripción |
|---|---|
| `200 OK` | Transferencia realizada exitosamente |
| `400 Bad Request` | Moneda incompatible o saldo insuficiente |
| `404 Not Found` | No existe la cuenta origen |
| `502 Bad Gateway` | Transferencia rechazada por Banelco |

**Ejemplo respuesta exitosa**
```json
{
  "estado": "EXITOSA",
  "mensaje": "Transferencia realizada con éxito"
}
```

**Ejemplo respuesta fallida**
```json
{
  "estado": "FALLIDA",
  "mensaje": "La transferencia fue rechazada por el servicio interbancario (Banelco)"
}
```

---

## Códigos de Error

Todos los errores devuelven el siguiente formato:

```json
{
  "errorCode": 6000,
  "errorMessage": "Descripción del error"
}
```

### BAD REQUEST (400)

| Código | Excepción | Descripción |
|---|---|---|
| 6000 | `UnderageException` | El cliente es menor de 18 años |
| 6001 | `NotFormatDateException` | Formato de fecha inválido |
| 6002 | `TipoCuentaNotSupportedException` | Tipo de cuenta no soportada |
| 6003 | `IllegalArgumentException` | Argumento inválido (DNI, campos vacíos, etc.) |
| 6004 | `MonedaIncompatibleException` | La moneda no coincide entre cuentas |
| 6005 | `SaldoInsuficienteException` | Saldo insuficiente para realizar la transferencia |

### NOT FOUND (404)

| Código | Excepción | Descripción |
|---|---|---|
| 7001 | `ClienteNoExistsException` | Cliente no encontrado |
| 7002 | `ClienteNoCuentaTipoMonedaException` | El cliente no tiene cuenta del tipo/moneda solicitada |
| 7004 | `CuentaNoEncontradaException` | Cuenta no encontrada |

### CONFLICT (409)

| Código | Excepción | Descripción |
|---|---|---|
| 8000 | `ClienteAlreadyExistsException` | Ya existe un cliente con ese DNI |
| 8001 | `CuentaAlreadyExistsException` | Ya existe esa cuenta |
| 8002 | `TipoCuentaAlreadyExistsException` | El cliente ya tiene ese tipo de cuenta |

### BAD GATEWAY (502)

| Código | Excepción | Descripción |
|---|---|---|
| 9000 | `TransferenciaFallidaException` | Transferencia rechazada por Banelco |