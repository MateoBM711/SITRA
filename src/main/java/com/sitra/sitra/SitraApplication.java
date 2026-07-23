package com.sitra.sitra;

import com.sitra.sitra.model.Cliente;
import com.sitra.sitra.model.TipoResponsabilidadAfip;
import com.sitra.sitra.repository.ClienteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class SitraApplication {

    public static void main(String[] args) {
        SpringApplication.run(SitraApplication.class, args);
    }

    @Bean
    CommandLineRunner cargarClientesDeEjemplo(ClienteRepository clienteRepository) {
        return args -> {
            if (clienteRepository.count() > 0) {
                return;
            }

            Cliente clienteUno = new Cliente(
                    "Transporte Norte SRL",
                    "30-71234567-8",
                    "11-4567-8901",
                    "administracion@transportenorte.com",
                    "Av. San Martin 1250, Buenos Aires",
                    TipoResponsabilidadAfip.RESPONSABLE_INSCRIPTO
            );
            clienteUno.setSaldoActual(new BigDecimal("152300.50"));

            Cliente clienteDos = new Cliente(
                    "Logistica del Sur SA",
                    "30-70987654-1",
                    "11-4321-7654",
                    "pagos@logisticadelsur.com",
                    "Ruta 2 Km 48, La Plata",
                    TipoResponsabilidadAfip.RESPONSABLE_INSCRIPTO
            );
            clienteDos.setSaldoActual(new BigDecimal("84500.00"));

            Cliente clienteTres = new Cliente(
                    "Distribuidora Centro",
                    "27-18456789-3",
                    "351-555-1200",
                    "contacto@distribuidoracentro.com",
                    "Bv. Illia 820, Cordoba",
                    TipoResponsabilidadAfip.MONOTRIBUTO
            );
            clienteTres.setSaldoActual(new BigDecimal("0.00"));

            Cliente clienteInactivo = new Cliente(
                    "Cliente dado de baja",
                    "20-11111111-2",
                    "11-1111-1111",
                    "baja@ejemplo.com",
                    "Calle Falsa 123",
                    TipoResponsabilidadAfip.CONSUMIDOR_FINAL
            );
            clienteInactivo.setActivo(false);

            clienteRepository.save(clienteUno);
            clienteRepository.save(clienteDos);
            clienteRepository.save(clienteTres);
            clienteRepository.save(clienteInactivo);
        };
    }
}
