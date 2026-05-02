package are.edu.utn.frbb.tup.sistemasBancarios.persistence.entity;

import are.edu.utn.frbb.tup.sistemasBancarios.model.TipoMoneda;
import are.edu.utn.frbb.tup.sistemasBancarios.model.Transferencia;

import java.time.LocalDate;

public class TransferenciaEntity extends BaseEntity{

    private final long cuentaOrigen;
    private final long cuentaDestino;
    private final double monto;
    private final double cargo;
    private final String tipoMoneda;
    private final LocalDate fechaTransferencia;
    private final String estado;
    private final boolean esExterna;

    public TransferenciaEntity(Transferencia transferencia) {
        super(transferencia.getIdTransferencia());
        this.cuentaOrigen = transferencia.getCuentaOrigen();
        this.cuentaDestino = transferencia.getCuentaDestino();
        this.monto = transferencia.getMonto();
        this.cargo = transferencia.getCargo();
        this.tipoMoneda = transferencia.getTipoMoneda().getText();
        this.fechaTransferencia = transferencia.getFechaTransferencia();
        this.estado = transferencia.getEstado();
        this.esExterna = transferencia.isEsExterna();
    }

    public Transferencia toTransferencia() {
        Transferencia t = new Transferencia();
        t.setIdTransferencia(super.getId());
        t.setCuentaOrigen(this.cuentaOrigen);
        t.setCuentaDestino(this.cuentaDestino);
        t.setMonto(this.monto);
        t.setCargo(this.cargo);
        t.setTipoMoneda(TipoMoneda.fromString(this.tipoMoneda));
        t.setFechaTransferencia(this.fechaTransferencia);
        t.setEstado(this.estado);
        t.setEsExterna(this.esExterna);
        return t;
    }

    public long getCuentaOrigen() { return cuentaOrigen; }
    public long getCuentaDestino() { return cuentaDestino; }
    public double getMonto() { return monto; }
    public double getCargo() { return cargo; }
    public String getTipoMoneda() { return tipoMoneda; }
    public LocalDate getFechaTransferencia() { return fechaTransferencia; }
    public String getEstado() { return estado; }
    public boolean isEsExterna() { return esExterna; }
}
