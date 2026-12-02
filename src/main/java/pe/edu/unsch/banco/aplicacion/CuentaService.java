package pe.edu.unsch.banco.aplicacion;

import pe.edu.unsch.banco.dominio.CuentaBancaria;
import pe.edu.unsch.banco.aplicacion.puertos.CuentaUseCase;
import pe.edu.unsch.banco.aplicacion.puertos.MovimientoRepository;
import java.math.BigDecimal;
import java.util.Objects;

/** Casos de uso. Conserva una sola cuenta activa en memoria durante la sesión. */
public final class CuentaService implements CuentaUseCase {
    private final MovimientoRepository repositorio;
    private CuentaBancaria cuenta;

    public CuentaService(MovimientoRepository repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "Repositorio obligatorio");
    }

    @Override
    public void registrarCuenta(String titular, BigDecimal saldoInicial) {
        if (cuenta != null) {
            throw new IllegalStateException("Ya existe una cuenta activa; no será reemplazada.");
        }
        CuentaBancaria nueva = new CuentaBancaria(titular, saldoInicial);
        repositorio.guardar("Cuenta creada | Titular: " + nueva.getTitular()
                + " | Saldo inicial: S/ " + nueva.getSaldo().toPlainString());
        cuenta = nueva;
    }

    /** Alias de compatibilidad: pruebas/código del laboratorio 07-A. */
    public void registrar(String titular, BigDecimal saldoInicial) {
        registrarCuenta(titular, saldoInicial);
    }

    @Override
    public void depositar(BigDecimal monto) {
        CuentaBancaria activa = obtenerCuenta();
        activa.depositar(monto);
        repositorio.guardar("Titular: " + activa.getTitular() + " | Deposito: S/ "
                + monto.setScale(2).toPlainString() + " | Saldo actual: S/ "
                + activa.getSaldo().toPlainString());
    }

    @Override
    public void retirar(BigDecimal monto) {
        CuentaBancaria activa = obtenerCuenta();
        activa.retirar(monto);
        repositorio.guardar("Titular: " + activa.getTitular() + " | Retiro: S/ "
                + monto.setScale(2).toPlainString() + " | Saldo actual: S/ "
                + activa.getSaldo().toPlainString());
    }

    @Override
    public BigDecimal consultarSaldo() {
        return obtenerCuenta().getSaldo();
    }

    @Override
    public String consultarTitular() {
        return obtenerCuenta().getTitular();
    }

    private CuentaBancaria obtenerCuenta() {
        if (cuenta == null) {
            throw new IllegalStateException("No hay una cuenta registrada en esta sesión.");
        }
        return cuenta;
    }
}
