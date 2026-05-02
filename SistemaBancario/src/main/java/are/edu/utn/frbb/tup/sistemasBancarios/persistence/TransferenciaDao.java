package are.edu.utn.frbb.tup.sistemasBancarios.persistence;

import are.edu.utn.frbb.tup.sistemasBancarios.model.Transferencia;

import java.util.List;

public interface TransferenciaDao {
    void save(Transferencia transferencia);
    List<Transferencia> findByCuentaOrigen(long numeroCuenta);
    List<Transferencia> findByCuentaDestino(long numeroCuenta);
}
