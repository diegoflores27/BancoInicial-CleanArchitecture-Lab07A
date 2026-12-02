# Laboratorio 07-B - Pruebas de Arquitectura Hexagonal

**Modalidad:** Individual  
**Base:** proyecto original de Laboratorio 07-A.  
**Ejecución utilizada:** `javac --release 17` (JDK 21 instalado) y `java -cp out/classes:out/test-classes pe.edu.unsch.banco.PruebasHexagonales`.  
**Resultado real de esta ejecución:** **8/8 aprobadas**. La batería verifica el comportamiento con comprobaciones y lanza `AssertionError` si falla una condición.

## Matriz de pruebas de la sección 8 de la guía

| ID | Entrada / caso | Resultado esperado | Resultado obtenido en ejecución automatizada | Estado |
|---|---|---|---|---|
| P01 | Registrar `Ana` con `1000` | Registro correcto | Cuenta creada; saldo `1000` | **Aprobado** |
| P02 | Depositar `500` | Saldo `1500` | Saldo `1500` | **Aprobado** |
| P03 | Retirar `200` | Saldo `1300` | Saldo `1300` | **Aprobado** |
| P04 | Retirar `2000` | Operación rechazada; saldo `1300` | Excepción esperada y saldo `1300` | **Aprobado** |
| P05 | Depositar `-10` | Operación rechazada | Excepción esperada y saldo `1300` | **Aprobado** |
| P06 | Ejecutar con adaptador TXT | Se agrega movimiento al archivo | TXT contiene **3 líneas**: registro, depósito y retiro | **Aprobado** |
| P07 | Ejecutar con adaptador memoria | Se agrega movimiento a la lista | `ArrayList` contiene **3 movimientos**; `listarMovimientos()` los expone | **Aprobado** |
| P08 | Cambiar TXT ↔ memoria | Sin cambios en dominio ni servicio | Mismo `CuentaService`, mismos importes, saldo `1300` e historial de **3 movimientos** con cada adaptador | **Aprobado** |

## Evidencia textual real de ejecución

```text
P01 APROBADA - Registro correcto; saldo 1000
P02 APROBADA - Depósito 500; saldo 1500
P03 APROBADA - Retiro 200; saldo 1300
P04 APROBADA - Retiro 2000 rechazado; saldo 1300
P05 APROBADA - Depósito -10 rechazado; saldo 1300
P06 APROBADA - TXT guarda 3 movimientos (registro, depósito y retiro)
P07 APROBADA - MEMORIA guarda 3 movimientos en ArrayList
P08 APROBADA - TXT <-> MEMORIA con el mismo CuentaService y saldo 1300
ADICIONAL: una nueva sesión no restaura cuentas: OK
RESULTADO: 8/8 PRUEBAS APROBADAS
```

Fuente del registro reproducible: `evidencias/resultados_pruebas_07b.txt`. Los ejemplos de interacción de consola con `--txt` y `--memoria` están en `evidencias/consola_txt.txt` y `evidencias/consola_memoria.txt`.

## Pasos de ejecución manual para recopilar capturas

1. Ejecutar `infraestructura.entrada.Main` con `--txt`, registrar `Ana` con `1000`, depositar `500`, retirar `200` y consultar el saldo (`1300`). Abrir `movimientos.txt` generado en la carpeta de trabajo de IntelliJ.
2. En esa sesión, probar retiro `2000` y depósito `-10`: ambos deben rechazarse sin reducir el saldo.
3. Salir con opción `5`. Cambiar **solo** `Program arguments` a `--memoria`, ejecutar el mismo flujo y salir: se imprime una lista con los 3 registros.
4. Ejecutar `PruebasHexagonales.java` y guardar una captura con `RESULTADO: 8/8 PRUEBAS APROBADAS`.
5. Comparar que `CuentaBancaria` y `CuentaService` no cambian entre ambas ejecuciones.

## Prueba de regresión 07-A

Se ejecutó la batería previa `PruebasBanco.java`, con resultado **7/7 pruebas correctas**. Registro en `evidencias/resultados_regresion_07a.txt`.

## Limitaciones

- La cuenta y su saldo permanecen **solo en memoria**, independientemente del adaptador de historial.
- El archivo TXT **no permite recuperar automáticamente saldos**.
- El historial en `ArrayList` se pierde al finalizar la ejecución.
- Las tablas anteriores registran **pruebas ejecutadas programáticamente**, no capturas de IntelliJ ni una verificación independiente hecha por el estudiante. Para el informe final, adjunta tus capturas reales de la demostración individual.
