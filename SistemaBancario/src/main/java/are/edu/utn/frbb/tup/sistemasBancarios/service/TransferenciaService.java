package are.edu.utn.frbb.tup.sistemasBancarios.service;

import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaRequestDto;
import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaResponseDto;
import are.edu.utn.frbb.tup.sistemasBancarios.model.TipoMoneda;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CuentaNoEncontradaException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.MonedaIncompatibleException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.SaldoInsuficienteException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.TransferenciaFallidaException;

public interface TransferenciaService {
    TransferenciaResponseDto realizarTransferencia(TransferenciaRequestDto dto)
            throws MonedaIncompatibleException, TransferenciaFallidaException,
            CuentaNoEncontradaException, SaldoInsuficienteException;


}
