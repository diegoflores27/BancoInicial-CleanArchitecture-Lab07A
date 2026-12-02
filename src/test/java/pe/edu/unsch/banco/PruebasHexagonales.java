package pe.edu.unsch.banco;

import pe.edu.unsch.banco.aplicacion.CuentaService;
import pe.edu.unsch.banco.aplicacion.puertos.CuentaUseCase;
import pe.edu.unsch.banco.aplicacion.puertos.MovimientoRepository;
import pe.edu.unsch.banco.infraestructura.salida.ArchivoMovimientoRepository;
import pe.edu.unsch.banco.infraestructura.salida.MemoriaMovimientoRepository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ocho escenarios de la guía 07-B, con verificaciones reales sin librerías externas. */
public final class PruebasHexagonales {
    private static int aprobadas = 0;
    private PruebasHexagonales() { }

    public static void main(String[] args) throws Exception {
        Path archivo = Files.createTempFile("lab07b-historial-", ".txt");
        try {
            Files.writeString(archivo, "");
            MovimientoRepository repositorioTxt = new ArchivoMovimientoRepository(archivo);
            CuentaUseCase cuenta = new CuentaService(repositorioTxt);

            cuenta.registrarCuenta("Ana", new BigDecimal("1000"));
            saldo(cuenta, "1000");
            ok("P01", "Registro correcto; saldo 1000");

            cuenta.depositar(new BigDecimal("500"));
            saldo(cuenta, "1500");
            ok("P02", "Depósito 500; saldo 1500");

            cuenta.retirar(new BigDecimal("200"));
            saldo(cuenta, "1300");
            ok("P03", "Retiro 200; saldo 1300");

            rechazada(() -> cuenta.retirar(new BigDecimal("2000")));
            saldo(cuenta, "1300");
            ok("P04", "Retiro 2000 rechazado; saldo 1300");

            rechazada(() -> cuenta.depositar(new BigDecimal("-10")));
            saldo(cuenta, "1300");
            ok("P05", "Depósito -10 rechazado; saldo 1300");

            List<String> lineas = Files.readAllLines(archivo);
            if (lineas.size() != 3 || !lineas.get(0).contains("Cuenta creada")
                    || !lineas.get(1).contains("Deposito: S/ 500.00")
                    || !lineas.get(2).contains("Retiro: S/ 200.00")) {
                throw new AssertionError("P06: TXT no contiene los tres movimientos esperados: " + lineas);
            }
            ok("P06", "TXT guarda 3 movimientos (registro, depósito y retiro)");

            MemoriaMovimientoRepository repositorioMemoria = new MemoriaMovimientoRepository();
            CuentaUseCase cuentaMemoria = new CuentaService(repositorioMemoria);
            operarMismoFlujo(cuentaMemoria);
            if (repositorioMemoria.listarMovimientos().size() != 3) {
                throw new AssertionError("P07: la lista debe tener 3 movimientos");
            }
            try {
                repositorioMemoria.listarMovimientos().add("alteración");
                throw new AssertionError("La lista debería ser de solo lectura");
            } catch (UnsupportedOperationException esperado) {
                // Contrato de consulta segura: lista devuelta no modificable.
            }
            ok("P07", "MEMORIA guarda 3 movimientos en ArrayList");

            // Misma clase de aplicación, mismo contrato y flujo. Solo cambia la instancia del puerto.
            Path segundoArchivo = Files.createTempFile("lab07b-cambio-", ".txt");
            try {
                Files.writeString(segundoArchivo, "");
                CuentaUseCase cuentaTxt2 = new CuentaService(new ArchivoMovimientoRepository(segundoArchivo));
                operarMismoFlujo(cuentaTxt2);
                saldo(cuentaTxt2, "1300");
                saldo(cuentaMemoria, "1300");
                if (Files.readAllLines(segundoArchivo).size() != repositorioMemoria.listarMovimientos().size()) {
                    throw new AssertionError("P08: historial distinto entre adaptadores");
                }
                ok("P08", "TXT <-> MEMORIA con el mismo CuentaService y saldo 1300");
            } finally {
                Files.deleteIfExists(segundoArchivo);
            }

            // Comprobación adicional didáctica: reiniciar no restaura el estado de la cuenta.
            CuentaUseCase nuevaSesion = new CuentaService(new MemoriaMovimientoRepository());
            rechazada(nuevaSesion::consultarSaldo);
            System.out.println("ADICIONAL: una nueva sesión no restaura cuentas: OK");
            System.out.println("RESULTADO: " + aprobadas + "/8 PRUEBAS APROBADAS");
        } finally {
            Files.deleteIfExists(archivo);
        }
    }

    private static void operarMismoFlujo(CuentaUseCase cuenta) {
        cuenta.registrarCuenta("Ana", new BigDecimal("1000"));
        cuenta.depositar(new BigDecimal("500"));
        cuenta.retirar(new BigDecimal("200"));
        saldo(cuenta, "1300");
    }

    private static void saldo(CuentaUseCase cuenta, String esperado) {
        if (cuenta.consultarSaldo().compareTo(new BigDecimal(esperado)) != 0) {
            throw new AssertionError("Saldo esperado " + esperado + ", obtenido " + cuenta.consultarSaldo());
        }
    }

    private static void rechazada(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException esperado) {
            return;
        }
        throw new AssertionError("Se esperaba rechazo de la operación");
    }

    private static void ok(String id, String descripcion) {
        aprobadas++;
        System.out.println(id + " APROBADA - " + descripcion);
    }
}
