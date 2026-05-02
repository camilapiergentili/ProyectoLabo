package are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation;

import are.edu.utn.frbb.tup.sistemasBancarios.model.Transferencia;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.AbstactDataBase;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.TransferenciaDao;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.entity.TransferenciaEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ImplementsTransferenciaDao extends AbstactDataBase implements TransferenciaDao {

    @Override
    protected String getEntityName() {
        return "TRANSFERENCIA";
    }

    @Override
    public void save(Transferencia transferencia) {
        TransferenciaEntity entity = new TransferenciaEntity(transferencia);
        getInMemoryDataBase().put(entity.getId(), entity);
    }

    @Override
    public List<Transferencia> findByCuentaOrigen(long numeroCuenta) {
        List<Transferencia> resultado = new ArrayList<>();
        for (Object obj : getInMemoryDataBase().values()) {
            TransferenciaEntity entity = (TransferenciaEntity) obj;
            if (entity.getCuentaOrigen() == numeroCuenta) {
                resultado.add(entity.toTransferencia());
            }
        }
        return resultado;
    }

    @Override
    public List<Transferencia> findByCuentaDestino(long numeroCuenta) {
        List<Transferencia> resultado = new ArrayList<>();
        for (Object obj : getInMemoryDataBase().values()) {
            TransferenciaEntity entity = (TransferenciaEntity) obj;
            if (entity.getCuentaDestino() == numeroCuenta) {
                resultado.add(entity.toTransferencia());
            }
        }
        return resultado;
    }
}
