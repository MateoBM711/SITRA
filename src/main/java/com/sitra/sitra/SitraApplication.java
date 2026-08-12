package com.sitra.sitra;

import com.sitra.sitra.clientes.Cliente;
import com.sitra.sitra.clientes.TipoResponsabilidadAfip;
import com.sitra.sitra.usuarios.Usuario;
import com.sitra.sitra.clientes.ClienteRepository;
import com.sitra.sitra.camiones.CamionRepository;
import com.sitra.sitra.choferes.ChoferRepository;
import com.sitra.sitra.documento.DocumentoRepository;
import com.sitra.sitra.clientes.MovimientoClienteRepository;
import com.sitra.sitra.proveedor.MovimientoProveedorRepository;
import com.sitra.sitra.proveedor.ProveedorRepository;
import com.sitra.sitra.viajes.ViajeRepository;
import com.sitra.sitra.usuarios.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.math.BigDecimal;

@SpringBootApplication
@EnableScheduling
public class SitraApplication {

    public static void main(String[] args) {
        SpringApplication.run(SitraApplication.class, args);
    }

    @Bean
    CommandLineRunner cargarDatosIniciales(ClienteRepository clienteRepository,
                                           CamionRepository camionRepository,
                                           ChoferRepository choferRepository,
                                           DocumentoRepository documentoRepository,
                                           MovimientoClienteRepository movimientoClienteRepository,
                                           MovimientoProveedorRepository movimientoProveedorRepository,
                                           ProveedorRepository proveedorRepository,
                                           ViajeRepository viajeRepository,
                                           AuthService authService) {
        return args -> {
            Usuario administrador = authService.crearAdministradorInicialSiNoExiste();
            asignarRegistrosExistentesAlAdministrador(
                    administrador.getId(), clienteRepository, camionRepository, choferRepository,
                    documentoRepository, movimientoClienteRepository, movimientoProveedorRepository,
                    proveedorRepository, viajeRepository);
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
            clienteUno.setUsuarioId(administrador.getId());

            Cliente clienteDos = new Cliente(
                    "Logistica del Sur SA",
                    "30-70987654-1",
                    "11-4321-7654",
                    "pagos@logisticadelsur.com",
                    "Ruta 2 Km 48, La Plata",
                    TipoResponsabilidadAfip.RESPONSABLE_INSCRIPTO
            );
            clienteDos.setSaldoActual(new BigDecimal("84500.00"));
            clienteDos.setUsuarioId(administrador.getId());

            Cliente clienteTres = new Cliente(
                    "Distribuidora Centro",
                    "27-18456789-3",
                    "351-555-1200",
                    "contacto@distribuidoracentro.com",
                    "Bv. Illia 820, Cordoba",
                    TipoResponsabilidadAfip.MONOTRIBUTO
            );
            clienteTres.setSaldoActual(new BigDecimal("0.00"));
            clienteTres.setUsuarioId(administrador.getId());

            Cliente clienteInactivo = new Cliente(
                    "Cliente dado de baja",
                    "20-11111111-2",
                    "11-1111-1111",
                    "baja@ejemplo.com",
                    "Calle Falsa 123",
                    TipoResponsabilidadAfip.CONSUMIDOR_FINAL
            );
            clienteInactivo.setActivo(false);
            clienteInactivo.setUsuarioId(administrador.getId());

            clienteRepository.save(clienteUno);
            clienteRepository.save(clienteDos);
            clienteRepository.save(clienteTres);
            clienteRepository.save(clienteInactivo);
        };
    }

    private void asignarRegistrosExistentesAlAdministrador(Long usuarioId,
                                                            ClienteRepository clienteRepository,
                                                            CamionRepository camionRepository,
                                                            ChoferRepository choferRepository,
                                                            DocumentoRepository documentoRepository,
                                                            MovimientoClienteRepository movimientoClienteRepository,
                                                            MovimientoProveedorRepository movimientoProveedorRepository,
                                                            ProveedorRepository proveedorRepository,
                                                            ViajeRepository viajeRepository) {
        var clientes = clienteRepository.findAllByUsuarioIdIsNull();
        clientes.forEach(cliente -> cliente.setUsuarioId(usuarioId));
        clienteRepository.saveAll(clientes);
        var camiones = camionRepository.findAllByUsuarioIdIsNull();
        camiones.forEach(camion -> camion.setUsuarioId(usuarioId));
        camionRepository.saveAll(camiones);
        var choferes = choferRepository.findAllByUsuarioIdIsNull();
        choferes.forEach(chofer -> chofer.setUsuarioId(usuarioId));
        choferRepository.saveAll(choferes);
        var documentos = documentoRepository.findAllByUsuarioIdIsNull();
        documentos.forEach(documento -> documento.setUsuarioId(usuarioId));
        documentoRepository.saveAll(documentos);
        var movimientosCliente = movimientoClienteRepository.findAllByUsuarioIdIsNull();
        movimientosCliente.forEach(movimiento -> movimiento.setUsuarioId(usuarioId));
        movimientoClienteRepository.saveAll(movimientosCliente);
        var movimientosProveedor = movimientoProveedorRepository.findAllByUsuarioIdIsNull();
        movimientosProveedor.forEach(movimiento -> movimiento.setUsuarioId(usuarioId));
        movimientoProveedorRepository.saveAll(movimientosProveedor);
        var proveedores = proveedorRepository.findAllByUsuarioIdIsNull();
        proveedores.forEach(proveedor -> proveedor.setUsuarioId(usuarioId));
        proveedorRepository.saveAll(proveedores);
        var viajes = viajeRepository.findAllByUsuarioIdIsNull();
        viajes.forEach(viaje -> viaje.setUsuarioId(usuarioId));
        viajeRepository.saveAll(viajes);
    }
}
