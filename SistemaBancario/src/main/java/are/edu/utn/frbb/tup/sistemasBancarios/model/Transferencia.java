package are.edu.utn.frbb.tup.sistemasBancarios.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Transferencia {


    private long idTransferencia;
    private long cuentaOrigen;
    private long cuentaDestino;
    private double monto;
    private double cargo;
    private TipoMoneda tipoMoneda;
    private LocalDate fechaTransferencia;
    private String estado; // "EXITOSA" o "FALLIDA"
    private boolean esExterna;
    private List<Movimientos> movimientos;

    private static int contador = 1;

    public Transferencia() {
        this.idTransferencia = contador++;
        this.fechaTransferencia = LocalDate.now();
        movimientos = new ArrayList<>();
    }

    public long getIdTransferencia() {
        return idTransferencia;
    }

    public void setIdTransferencia(long idTransferencia) {
        this.idTransferencia = idTransferencia;
    }

    public long getCuentaOrigen() {
        return cuentaOrigen;
    }

    public void setCuentaOrigen(long cuentaOrigen) {
        this.cuentaOrigen = cuentaOrigen;
    }

    public long getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(long cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public double getCargo() {
        return cargo;
    }

    public void setCargo(double cargo) {
        this.cargo = cargo;
    }

    public TipoMoneda getTipoMoneda() {
        return tipoMoneda;
    }

    public void setTipoMoneda(TipoMoneda tipoMoneda) {
        this.tipoMoneda = tipoMoneda;
    }

    public LocalDate getFechaTransferencia() {
        return fechaTransferencia;
    }

    public void setFechaTransferencia(LocalDate fechaTransferencia) {
        this.fechaTransferencia = fechaTransferencia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isEsExterna() {
        return esExterna;
    }

    public void setEsExterna(boolean esExterna) {
        this.esExterna = esExterna;
    }

    public List<Movimientos> getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(Movimientos movimiento) {
        this.movimientos.add(movimiento);
    }
}
