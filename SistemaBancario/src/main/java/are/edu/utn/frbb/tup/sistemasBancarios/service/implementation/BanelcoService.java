package are.edu.utn.frbb.tup.sistemasBancarios.service.implementation;

import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class BanelcoService {

    private final Random random = new Random();

    /**
     * Simula la transferencia a un banco externo a través de Banelco.
     * @return true si la transferencia fue exitosa, false si falló
     */
    public boolean realizarTransferenciaExterna(long cuentaOrigen, long cuentaDestino, double monto, String moneda) {
        // Simulación: 90% de probabilidad de éxito
        return random.nextInt(10) != 0;
    }
}
