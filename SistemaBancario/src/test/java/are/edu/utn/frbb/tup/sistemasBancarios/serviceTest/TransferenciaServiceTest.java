package are.edu.utn.frbb.tup.sistemasBancarios.serviceTest;


import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaRequestDto;
import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaResponseDto;
import are.edu.utn.frbb.tup.sistemasBancarios.model.Cuenta;
import are.edu.utn.frbb.tup.sistemasBancarios.model.TipoCuenta;
import are.edu.utn.frbb.tup.sistemasBancarios.model.TipoMoneda;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CuentaNoEncontradaException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.MonedaIncompatibleException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.SaldoInsuficienteException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.TransferenciaFallidaException;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsCuentaDao;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsMovimientoDao;
import are.edu.utn.frbb.tup.sistemasBancarios.persistence.implementation.ImplementsTransferenciaDao;
import are.edu.utn.frbb.tup.sistemasBancarios.service.TransferenciaService;
import are.edu.utn.frbb.tup.sistemasBancarios.service.implementation.BanelcoService;
import are.edu.utn.frbb.tup.sistemasBancarios.service.implementation.CuentaServiceImplementation;
import are.edu.utn.frbb.tup.sistemasBancarios.service.implementation.TransferenciaServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferenciaServiceTest {

    @InjectMocks
    private TransferenciaServiceImplementation transferenciaService;

    @Mock
    private CuentaServiceImplementation cuentaService;

    @Mock
    private ImplementsCuentaDao cuentaDao;

    @Mock
    private ImplementsMovimientoDao movimientoDao;

    @Mock
    private BanelcoService banelcoService;

    @Mock
    private ImplementsTransferenciaDao transferenciaDao;

    private Cuenta cuentaOrigen;
    private Cuenta cuentaDestino;

    @BeforeEach
    void setUp() {
        cuentaOrigen = new Cuenta();
        cuentaOrigen.setNumeroCuenta(1111111111111111111L);
        cuentaOrigen.setSaldo(500_000.0);
        cuentaOrigen.setTipoMoneda(TipoMoneda.ARS);
        cuentaOrigen.setTipoCuenta(TipoCuenta.CAJA_AHORRO);

        cuentaDestino = new Cuenta();
        cuentaDestino.setNumeroCuenta(2222222222222222222L);
        cuentaDestino.setSaldo(100_000.0);
        cuentaDestino.setTipoMoneda(TipoMoneda.ARS);
        cuentaDestino.setTipoCuenta(TipoCuenta.CAJA_AHORRO);
    }

    // -----------------------------------------------------------------------
    // TRANSFERENCIAS INTERNAS (mismo banco)
    // -----------------------------------------------------------------------

    @Test
    void transferencia_interna_exitosa_sin_cargo() throws Exception {
        // Transferencia de $500 en ARS (menor al umbral de $1.000.000, sin cargo)
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 500.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        TransferenciaResponseDto response = transferenciaService.realizarTransferencia(dto);

        assertEquals("EXITOSA", response.getEstado());
        assertEquals(499_500.0, cuentaOrigen.getSaldo(), 0.001);  // descontó $500
        assertEquals(100_500.0, cuentaDestino.getSaldo(), 0.001); // acreditó $500
        verify(cuentaDao, times(2)).update(any(Cuenta.class));
    }

    @Test
    void transferencia_interna_exitosa_con_cargo_ars() throws Exception {
        // Transferencia de $2.000.000 en ARS -> cargo 2% = $40.000
        cuentaOrigen.setSaldo(3_000_000.0);
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 2_000_000.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        TransferenciaResponseDto response = transferenciaService.realizarTransferencia(dto);

        assertEquals("EXITOSA", response.getEstado());
        // saldo origen: 3.000.000 - 2.000.000 (monto) - 40.000 (cargo 2%) = 960.000
        assertEquals(960_000.0, cuentaOrigen.getSaldo(), 0.001);
        // saldo destino: 100.000 + 2.000.000 = 2.100.000
        assertEquals(2_100_000.0, cuentaDestino.getSaldo(), 0.001);
    }

    @Test
    void transferencia_interna_exitosa_con_cargo_usd() throws Exception {
        // Transferencia de U$S 10.000 -> cargo 0.5% = U$S 50
        cuentaOrigen.setTipoMoneda(TipoMoneda.USD);
        cuentaOrigen.setSaldo(20_000.0);
        cuentaDestino.setTipoMoneda(TipoMoneda.USD);

        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 10_000.0, "dolares");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        TransferenciaResponseDto response = transferenciaService.realizarTransferencia(dto);

        assertEquals("EXITOSA", response.getEstado());
        // saldo origen: 20.000 - 10.000 - 50 (cargo) = 9.950
        assertEquals(9_950.0, cuentaOrigen.getSaldo(), 0.001);
        // saldo destino: 100.000 + 10.000 = 110.000
        assertEquals(110_000.0, cuentaDestino.getSaldo(), 0.001);
    }

    // -----------------------------------------------------------------------
    // TRANSFERENCIAS EXTERNAS (Banelco)
    // -----------------------------------------------------------------------

    @Test
    void transferencia_externa_exitosa_via_banelco() throws Exception {
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 9223372036854775807L, 1000.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino()))
                .thenThrow(new CuentaNoEncontradaException("No existe"));
        when(banelcoService.realizarTransferenciaExterna(anyLong(), anyLong(), anyDouble(), anyString()))
                .thenReturn(true);

        TransferenciaResponseDto response = transferenciaService.realizarTransferencia(dto);

        assertEquals("EXITOSA", response.getEstado());
        // Solo se debita la cuenta origen
        assertEquals(499_000.0, cuentaOrigen.getSaldo(), 0.001);
        verify(cuentaDao, times(1)).update(cuentaOrigen); // solo una actualización
    }

    @Test
    void transferencia_externa_fallida_por_banelco() throws Exception {
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 9223372036854775807L, 1000.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino()))
                .thenThrow(new CuentaNoEncontradaException("No existe"));
        when(banelcoService.realizarTransferenciaExterna(anyLong(), anyLong(), anyDouble(), anyString()))
                .thenReturn(false);

        assertThrows(TransferenciaFallidaException.class,
                () -> transferenciaService.realizarTransferencia(dto));

        // El saldo NO debe haber cambiado
        assertEquals(500_000.0, cuentaOrigen.getSaldo(), 0.001);
        verify(cuentaDao, never()).update(any());
    }

    // -----------------------------------------------------------------------
    // VALIDACIONES DE NEGOCIO
    // -----------------------------------------------------------------------

    @Test
    void lanza_excepcion_si_saldo_insuficiente() throws Exception {
        cuentaOrigen.setSaldo(100.0);
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 500.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        assertThrows(SaldoInsuficienteException.class,
                () -> transferenciaService.realizarTransferencia(dto));

        verify(cuentaDao, never()).update(any());
    }

    @Test
    void lanza_excepcion_si_moneda_dto_no_coincide_con_cuenta_origen() throws Exception {
        // La cuenta origen es ARS pero el DTO dice "dolares"
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 500.0, "dolares");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);

        assertThrows(MonedaIncompatibleException.class,
                () -> transferenciaService.realizarTransferencia(dto));

        verify(cuentaDao, never()).update(any());
    }

    @Test
    void lanza_excepcion_si_moneda_cuenta_destino_es_diferente() throws Exception {
        // Cuenta origen ARS, cuenta destino USD
        cuentaDestino.setTipoMoneda(TipoMoneda.USD);
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 500.0, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        assertThrows(MonedaIncompatibleException.class,
                () -> transferenciaService.realizarTransferencia(dto));

        verify(cuentaDao, never()).update(any());
    }

    @Test
    void lanza_excepcion_si_saldo_insuficiente_considerando_cargo() throws Exception {
        // Saldo: $1.050.000, monto: $1.000.000, cargo 2% = $20.000 -> total $1.020.000 > saldo
        cuentaOrigen.setSaldo(1_010_000.0);
        TransferenciaRequestDto dto = buildDto(1111111111111111111L, 2222222222222222222L, 1_000_000.1, "pesos");

        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaOrigen())).thenReturn(cuentaOrigen);
        when(cuentaService.buscarCuentaPorNumero(dto.getCuentaDestino())).thenReturn(cuentaDestino);

        assertThrows(SaldoInsuficienteException.class,
                () -> transferenciaService.realizarTransferencia(dto));
    }

    // -----------------------------------------------------------------------
    // TESTS DE calcularCargo
    // -----------------------------------------------------------------------

    @Test
    void calcularCargo_ars_sin_cargo() {
        double cargo = transferenciaService.calcularCargo(999_999.0, TipoMoneda.ARS);
        assertEquals(0.0, cargo, 0.001);
    }

    @Test
    void calcularCargo_ars_con_cargo() {
        double cargo = transferenciaService.calcularCargo(2_000_000.0, TipoMoneda.ARS);
        assertEquals(40_000.0, cargo, 0.001);
    }

    @Test
    void calcularCargo_usd_sin_cargo() {
        double cargo = transferenciaService.calcularCargo(4_999.0, TipoMoneda.USD);
        assertEquals(0.0, cargo, 0.001);
    }

    @Test
    void calcularCargo_usd_con_cargo() {
        double cargo = transferenciaService.calcularCargo(10_000.0, TipoMoneda.USD);
        assertEquals(50.0, cargo, 0.001);
    }


    private TransferenciaRequestDto buildDto(long origen, long destino, double monto, String moneda) {
        TransferenciaRequestDto  dto = new TransferenciaRequestDto();
        dto.setCuentaOrigen(origen);
        dto.setCuentaDestino(destino);
        dto.setMonto(monto);
        dto.setMoneda(moneda);
        return dto;
    }
}
