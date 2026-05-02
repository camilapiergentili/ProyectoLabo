package are.edu.utn.frbb.tup.sistemasBancarios.service.implementation;

import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaRequestDto;
import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaResponseDto;
import are.edu.utn.frbb.tup.sistemasBancarios.model.*;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CuentaNoEncontradaException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.MonedaIncompatibleException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.SaldoInsuficienteException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.TransferenciaFallidaException;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsCuentaDao;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsMovimientoDao;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsTransferenciaDao;
import are.edu.utn.frbb.tup.sistemasBancarios.service.TransferenciaService;
import jakarta.websocket.OnError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransferenciaServiceImplementation implements TransferenciaService {


    private static final double UMBRAL_CARGO_ARS = 1_000_000.0;
    private static final double CARGO_ARS = 0.02;

    private static final double UMBRAL_CARGO_USD = 5_000.0;
    private static final double CARGO_USD = 0.005;

    @Autowired
    private CuentaServiceImplementation cuentaService;

    @Autowired
    private ImplementsCuentaDao cuentaDao;

    @Autowired
    private ImplementsMovimientoDao movimientoDao;

    @Autowired
    private BanelcoService banelcoService;

    @Autowired
    private ImplementsTransferenciaDao transferenciaDao;

    @Override
    public TransferenciaResponseDto realizarTransferencia(TransferenciaRequestDto dto)
            throws MonedaIncompatibleException, TransferenciaFallidaException,
            CuentaNoEncontradaException, SaldoInsuficienteException {

        Cuenta cuentaOrigen = cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen());
        TipoMoneda moneda = validarMonedaOrigen(cuentaOrigen, dto.getMoneda());

        Cuenta cuentaDestino = buscarCuentaDestino(dto.getCuentaDestino());
        boolean esExterna = (cuentaDestino == null);

        if (!esExterna) validarMonedaDestino(cuentaDestino, moneda);

        double cargo = calcularCargo(dto.getMonto(), moneda);
        validarSaldo(cuentaOrigen, dto.getMonto(), cargo);

        if (esExterna) {
            ejecutarTransferenciaExterna(dto, cuentaOrigen, moneda, cargo);
        } else {
            ejecutarTransferenciaInterna(dto, cuentaOrigen, cuentaDestino, moneda, cargo);
        }

        return new TransferenciaResponseDto("EXITOSA", "Transferencia realizada con éxito");
    }

    private TipoMoneda validarMonedaOrigen(Cuenta cuentaOrigen, String monedaDto) throws MonedaIncompatibleException {
        TipoMoneda moneda = TipoMoneda.fromString(monedaDto);
        if (!cuentaOrigen.getTipoMoneda().equals(moneda)) {
            throw new MonedaIncompatibleException(
                    "La moneda solicitada (" + monedaDto + ") no coincide con la moneda de la cuenta origen");
        }
        return moneda;
    }

    private Cuenta buscarCuentaDestino(long numeroCuenta) {
        try {
            return cuentaService.buscarCuentaPorNumero(numeroCuenta);
        } catch (CuentaNoEncontradaException e) {
            return null; // cuenta externa -> se delega a Banelco
        }
    }

    private void validarMonedaDestino(Cuenta cuentaDestino, TipoMoneda moneda) throws MonedaIncompatibleException {
        if (!cuentaDestino.getTipoMoneda().equals(moneda)) {
            throw new MonedaIncompatibleException(
                    "La moneda de la cuenta destino no coincide con la moneda solicitada");
        }
    }

    private void validarSaldo(Cuenta cuentaOrigen, double monto, double cargo) throws SaldoInsuficienteException {
        double totalADebitar = monto + cargo;
        if (cuentaOrigen.getSaldo() < totalADebitar) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente. Saldo actual: " + cuentaOrigen.getSaldo() +
                            ". Total a debitar (monto + cargo): " + totalADebitar);
        }
    }

    private void ejecutarTransferenciaExterna(TransferenciaRequestDto dto, Cuenta cuentaOrigen,
                                              TipoMoneda moneda, double cargo)
            throws TransferenciaFallidaException {

        if (!banelcoService.realizarTransferenciaExterna(
                dto.getCuentaOrigen(), dto.getCuentaDestino(), dto.getMonto(), dto.getMoneda())) {
            throw new TransferenciaFallidaException(
                    "La transferencia fue rechazada por el servicio interbancario (Banelco)");
        }

        cuentaOrigen.setSaldo(cuentaOrigen.getSaldo() - (dto.getMonto() + cargo));
        cuentaDao.update(cuentaOrigen);
        registrarMovimiento(cuentaOrigen, dto.getMonto(), TipoTransaccion.TRANSFERENCIA,
                "Transferencia externa a cuenta " + dto.getCuentaDestino() +
                        (cargo > 0 ? " (cargo aplicado: " + cargo + ")" : ""));
        persistirTransferencia(dto, moneda, cargo, "EXITOSA", true);
    }

    private void ejecutarTransferenciaInterna(TransferenciaRequestDto dto, Cuenta cuentaOrigen,
                                              Cuenta cuentaDestino, TipoMoneda moneda, double cargo) {

        cuentaOrigen.setSaldo(cuentaOrigen.getSaldo() - (dto.getMonto() + cargo));
        cuentaDestino.setSaldo(cuentaDestino.getSaldo() + dto.getMonto());

        cuentaDao.update(cuentaOrigen);
        cuentaDao.update(cuentaDestino);

        registrarMovimiento(cuentaOrigen, dto.getMonto(), TipoTransaccion.TRANSFERENCIA,
                "Transferencia a cuenta " + dto.getCuentaDestino() +
                        (cargo > 0 ? " (cargo aplicado: " + cargo + ")" : ""));
        registrarMovimiento(cuentaDestino, dto.getMonto(), TipoTransaccion.TRANSFERENCIA,
                "Transferencia recibida desde cuenta " + dto.getCuentaOrigen());

        persistirTransferencia(dto, moneda, cargo, "EXITOSA", false);
    }

    public double calcularCargo(double monto, TipoMoneda moneda) {
        if (moneda == TipoMoneda.ARS && monto > UMBRAL_CARGO_ARS) {
            return monto * CARGO_ARS;
        }
        if (moneda == TipoMoneda.USD && monto > UMBRAL_CARGO_USD) {
            return monto * CARGO_USD;
        }
        return 0.0;
    }

    private void persistirTransferencia(TransferenciaRequestDto dto, TipoMoneda moneda, double cargo, String estado, boolean esExterna) {
        Transferencia transferencia = new Transferencia();
        transferencia.setCuentaOrigen(dto.getCuentaOrigen());
        transferencia.setCuentaDestino(dto.getCuentaDestino());
        transferencia.setMonto(dto.getMonto());
        transferencia.setCargo(cargo);
        transferencia.setTipoMoneda(moneda);
        transferencia.setEstado(estado);
        transferencia.setEsExterna(esExterna);
        transferenciaDao.save(transferencia);
    }

    private void registrarMovimiento(Cuenta cuenta, double monto, TipoTransaccion tipo, String descripcion) {
        Movimientos movimiento = new Movimientos();
        movimiento.setMonto(monto);
        movimiento.setTipoTransaccion(tipo);
        movimiento.setDescripcion(descripcion);
        movimiento.setCuenta(cuenta);
        cuenta.addMovimientos(movimiento);
        movimientoDao.save(movimiento);
    }
}
