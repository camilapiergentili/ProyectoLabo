package are.edu.utn.frbb.tup.sistemasBancarios.controller;

import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CantidadNegativaException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.ClienteNoExistsException;
import are.edu.utn.frbb.tup.sistemasBancarios.model.exception.CuentaNoEncontradaException;
import are.edu.utn.frbb.tup.sistemasBancarios.service.MovimientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movimiento")
public class MovimientoController {

    @Autowired
    MovimientoService movimientoService;

    @PostMapping("/depositar/{nroCuenta}")
    public ResponseEntity<Object> depositar(@PathVariable long nroCuenta, @RequestBody double monto)
            throws CantidadNegativaException, ClienteNoExistsException, CuentaNoEncontradaException {
        movimientoService.depositar(nroCuenta, monto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Deposito realizado con exito");
    }

    @GetMapping("/consultar-saldo/{nroCuenta}")
    public double consultarSaldo(@PathVariable long nroCuenta) throws CuentaNoEncontradaException {
        return movimientoService.consultaSaldo(nroCuenta);
    }

}
