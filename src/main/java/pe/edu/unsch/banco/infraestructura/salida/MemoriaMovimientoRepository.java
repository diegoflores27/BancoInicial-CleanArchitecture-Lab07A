package pe.edu.unsch.banco.infraestructura.salida;

import pe.edu.unsch.banco.aplicacion.puertos.MovimientoRepository;
import java.util.ArrayList;
import java.util.List;

/** Adaptador de salida temporal: no escribe disco ni conserva datos al cerrar. */
public final class MemoriaMovimientoRepository implements MovimientoRepository {
    private final List<String> movimientos = new ArrayList<>();

    @Override
    public void guardar(String movimiento) {
        movimientos.add(movimiento);
    }

    /** Copia inmutable para consultar evidencias sin exponer la lista interna. */
    public List<String> listarMovimientos() {
        return List.copyOf(movimientos);
    }
}
