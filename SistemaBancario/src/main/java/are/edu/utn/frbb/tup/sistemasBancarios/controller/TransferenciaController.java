package are.edu.utn.frbb.tup.sistemasBancarios.controller;

import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaRequestDto;
import are.edu.utn.frbb.tup.sistemasBancarios.controller.dto.TransferenciaResponseDto;
import are.edu.utn.frbb.tup.sistemasBancarios.controller.validations.ValidationInput;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CuentaNoEncontradaException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.MonedaIncompatibleException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.SaldoInsuficienteException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.TransferenciaFallidaException;
import are.edu.utn.frbb.tup.sistemasBancarios.service.TransferenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transferencia")
public class TransferenciaController {

    @Autowired
    TransferenciaService transferenciaService;

    @Autowired
    ValidationInput validationInput;

    @PostMapping
    public ResponseEntity<TransferenciaResponseDto> realizarTransferencia(@RequestBody TransferenciaRequestDto transferenciaRequestDto)
            throws MonedaIncompatibleException, TransferenciaFallidaException, CuentaNoEncontradaException, SaldoInsuficienteException {
        validationInput.validarNumeroCuenta(transferenciaRequestDto.getCuentaOrigen());
        validationInput.validarNumeroCuenta(transferenciaRequestDto.getCuentaDestino());
        TransferenciaResponseDto response = transferenciaService.realizarTransferencia(transferenciaRequestDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
