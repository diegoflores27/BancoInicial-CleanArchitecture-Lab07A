# Laboratorio 07-B - Arquitectura Hexagonal (Ports and Adapters)

**Curso:** Construcción y Evolución de Software (IS-388)  
**Modalidad:** individual  
**Continuación:** proyecto funcional del laboratorio 07-A, sin rehacer la lógica bancaria.  
**Java:** 17 o superior. **IDE recomendado:** IntelliJ IDEA.  

## Objetivo
Elegir entre dos implementaciones del puerto `MovimientoRepository` (TXT y memoria) sin modificar `CuentaBancaria` ni las reglas del negocio. Se mantiene una sola cuenta activa por ejecución.

## Estructura

```text
src/main/java/pe/edu/unsch/banco/
├── dominio/CuentaBancaria.java
├── aplicacion/
│   ├── puertos/CuentaUseCase.java                 <- PUERTO DE ENTRADA
│   ├── puertos/MovimientoRepository.java         <- PUERTO DE SALIDA
│   └── CuentaService.java                        <- IMPLEMENTA CuentaUseCase
├── infraestructura/
│   ├── entrada/Main.java                         <- ADAPTADOR DE ENTRADA
│   └── salida/
│       ├── ArchivoMovimientoRepository.java     <- ADAPTADOR TXT
│       └── MemoriaMovimientoRepository.java     <- ADAPTADOR ARRAYLIST
└── Main.java                                     <- lanzador compatible con 07-A
src/test/java/pe/edu/unsch/banco/
├── PruebasBanco.java                             <- pruebas 07-A, conservadas
└── PruebasHexagonales.java                       <- pruebas 07-B, P01-P08
```

### Arquitectura / dirección de dependencias

```text
Consola Main (adaptador de entrada)
        |
        v
CuentaUseCase (puerto de entrada)
        ^
        | implementa
CuentaService (casos de uso) ---> CuentaBancaria (dominio)
        |
        v
MovimientoRepository (puerto de salida)
        ^                       ^
        | implementa            | implementa
ArchivoMovimientoRepository    MemoriaMovimientoRepository
      (TXT)                         (ArrayList)
```

El núcleo **nunca** importa clases de `infraestructura`. La consola conoce las implementaciones exclusivamente para construir y configurar el repositorio.

## Cómo abrir y ejecutar en IntelliJ

1. Guarda una copia de seguridad del proyecto 07-A; este ZIP conserva también `codigo_inicial/` y la documentación previa en `documentacion/07A/`.
2. Abre como proyecto Maven la carpeta que contiene `pom.xml`.
3. Selecciona un JDK 17 o superior y espera la indexación.
4. Abre `pe.edu.unsch.banco.infraestructura.entrada.Main`.
5. Haz clic en el botón ▶ situado junto al método `main`.
6. **Modo TXT**: en **Run > Edit Configurations > Program arguments**, coloca `--txt` (o déjalo vacío). Aparece `ADAPTADOR ACTIVO: TXT`. Ejecuta operaciones y revisa `movimientos.txt` en la carpeta de ejecución.
7. **Modo memoria**: cambia **solo** `Program arguments` por `--memoria` y vuelve a ejecutar. Aparece `ADAPTADOR ACTIVO: MEMORIA`. Al salir (opción 5), el programa lista los movimientos que permanecieron en el `ArrayList`.
8. Para las pruebas automatizadas, ejecuta como programa Java `pe.edu.unsch.banco.PruebasHexagonales`, que imprime las ocho verificaciones P01-P08.

> La alternativa del adaptador se determina **únicamente** en `infraestructura/entrada/Main.java` (punto de composición). En la guía se cambia la instanciación de repositorio. Aquí se facilita la demostración usando `--txt` o `--memoria`, sin necesidad de editar código entre ejecuciones.

## Terminal (Maven)

```bash
mvn clean test
java -cp target/classes pe.edu.unsch.banco.infraestructura.entrada.Main --txt
java -cp target/classes pe.edu.unsch.banco.infraestructura.entrada.Main --memoria
```

`mvn test` **compila** el código, pero no ejecuta automáticamente `PruebasHexagonales`: la batería de ocho casos es una clase Java ejecutable y no una clase JUnit.

Para ejecutarla en Windows:

```powershell
java -cp "target/classes;target/test-classes" pe.edu.unsch.banco.PruebasHexagonales
```

En Linux/macOS:

```bash
java -cp target/classes:target/test-classes pe.edu.unsch.banco.PruebasHexagonales
```

También se puede ejecutar la prueba heredada de 07-A, `PruebasBanco`, de la misma manera.

## Matriz de pruebas 07-B

Consulta [`pruebas.md`](pruebas.md). Los ocho casos se ejecutan en `PruebasHexagonales.java`; los resultados observados se respaldan en `evidencias/resultados_pruebas_07b.txt`. Consulta [`EVIDENCIAS_07B.md`](EVIDENCIAS_07B.md) para capturas y notas.

## Limitaciones conocidas

- Tanto el TXT como la lista guardan **movimientos**, nunca reconstruyen cuentas ni saldos al reiniciar.
- La cuenta activa y su saldo viven solamente en la instancia de `CuentaService`.
- La lista en memoria desaparece al finalizar el proceso.
- Se conserva la regla 07-A de no reemplazar una cuenta activa por un segundo registro.
- `movimientos.txt` se ignora en Git porque contiene un historial local generado durante las pruebas manuales.

## Demostración individual

Ejecuta primero `--txt`: registra Ana con 1000, deposita 500 y retira 200 (saldo final 1300). Abre `movimientos.txt`; luego cierra y ejecuta `--memoria`, repite el mismo flujo y usa la opción 5 para mostrar el historial de la lista. Señala que solo cambió el argumento de arranque: `CuentaBancaria`, `CuentaService`, `CuentaUseCase` y `MovimientoRepository` son los mismos.

## Archivos y continuidad

- `DIAGNOSTICO.md`: diagnóstico original 07-A.
- `documentacion/07A/`: documentos originales de 07-A.
- `pruebas.md`: matriz 07-B, 8 casos.
- `SUSTENTACION_07B.md`: respuestas a las 5 preguntas de la guía.
- `EVIDENCIAS_07B.md`: orden de capturas y notas.
- `evidencias/`: resultado de verificaciones ejecutadas en este entorno.
- `codigo_inicial/`: código monolítico entregado para 07-A.

**No se ha publicado automáticamente ningún archivo a GitHub**. Si quieres publicarlo, crea un commit del 07-B en tu repositorio (idealmente una rama `feature/hexagonal`) y verifica el estado de tu remoto.
