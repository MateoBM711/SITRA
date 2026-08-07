package com.sitra.sitra.viajes;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.choferes.Chofer;
import com.sitra.sitra.clientes.Cliente;
import com.sitra.sitra.camiones.CamionRepository;
import com.sitra.sitra.choferes.ChoferRepository;
import com.sitra.sitra.clientes.ClienteRepository;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Controller
@RequestMapping("/viajes")
public class ViajeController {
    private final ViajeRepository viajeRepository;
    private final CamionRepository camionRepository;
    private final ChoferRepository choferRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    public ViajeController(ViajeRepository viajeRepository,
                           CamionRepository camionRepository,
                           ChoferRepository choferRepository,
                           ClienteRepository clienteRepository) {
        this.viajeRepository = viajeRepository;
        this.camionRepository = camionRepository;
        this.choferRepository = choferRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public String listarViajes(@RequestParam(required = false) Long choferId, Model model, HttpSession session){
        Long usuarioId = usuarioId(session);
        var choferFiltro = choferId == null ? null : choferRepository.findByIdAndUsuarioId(choferId, usuarioId).orElseThrow();
        var viajes = choferId == null
                ? viajeRepository.findAllByUsuarioIdOrderByActivoDescFechaDesc(usuarioId)
                : viajeRepository.findAllByChoferIdAndUsuarioIdOrderByActivoDescFechaDesc(choferId, usuarioId);
        LocalDate hoy = LocalDate.now();
        LocalDate inicioSemana = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        double cobradoTotal = viajes.stream()
                .filter(Viaje::isActivo)
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();
        double cobradoSemana = viajes.stream()
                .filter(viaje -> viaje.isActivo() && viaje.getFecha() != null
                        && !viaje.getFecha().isBefore(inicioSemana) && !viaje.getFecha().isAfter(hoy))
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();
        double cobradoMes = viajes.stream()
                .filter(viaje -> viaje.isActivo() && viaje.getFecha() != null
                        && !viaje.getFecha().isBefore(inicioMes) && !viaje.getFecha().isAfter(hoy))
                .mapToDouble(viaje -> viaje.getIngresoBruto() != null ? viaje.getIngresoBruto() : 0.0)
                .sum();

        model.addAttribute("viajes", viajes);
        model.addAttribute("cobradoSemana", cobradoSemana);
        model.addAttribute("cobradoMes", cobradoMes);
        model.addAttribute("cobradoTotal", cobradoTotal);
        model.addAttribute("choferFiltro", choferFiltro);
        return "viajes/listaViajes";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("viaje", viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).orElseThrow());
        return "viajes/detalleViaje";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model, HttpSession session){
        model.addAttribute("viaje", new Viaje());
        cargarDatosFormulario(model, usuarioId(session));
        return "viajes/formularioViaje";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, HttpSession session) {
        Long usuarioId = usuarioId(session);
        Viaje viaje = viajeRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow();
        model.addAttribute("viaje", viaje);
        cargarDatosFormulario(model, usuarioId);
        return "viajes/formularioViaje";
    }

    @PostMapping("/guardar")
    public String guardarViaje(@ModelAttribute("viaje") Viaje viaje, HttpSession session){
        Long usuarioId = usuarioId(session);
        if (viaje.getId() != null && viaje.getId() > 0) {
            Viaje viajeActual = viajeRepository.findByIdAndUsuarioId(viaje.getId(), usuarioId).orElseThrow();
            viaje.setActivo(viajeActual.isActivo());
            if (viaje.getFecha() == null) {
                viaje.setFecha(viajeActual.getFecha());
            }
        } else {
            viaje.setActivo(true);
        }
        viaje.setUsuarioId(usuarioId);
        viaje.setCamion(camionRepository.findByIdAndUsuarioId(viaje.getCamion().getId(), usuarioId).orElseThrow());
        viaje.setChofer(choferRepository.findByIdAndUsuarioId(viaje.getChofer().getId(), usuarioId).orElseThrow());
        viaje.setCliente(clienteRepository.findByIdAndUsuarioId(viaje.getCliente().getId(), usuarioId).orElseThrow());
        viajeRepository.save(viaje);
        return "redirect:/viajes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarViaje(@PathVariable Long id, HttpSession session) {
        viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(viaje -> {
            viaje.setActivo(false);
            viajeRepository.save(viaje);
        });
        return "redirect:/viajes";
    }

    // ReactivaciÃ³n de un viaje dado de baja lÃ³gica.
    @PostMapping("/reactivar/{id}")
    public String reactivarViaje(@PathVariable Long id, HttpSession session) {
        viajeRepository.findByIdAndUsuarioId(id, usuarioId(session)).ifPresent(viaje -> {
            viaje.setActivo(true);
            viajeRepository.save(viaje);
        });
        return "redirect:/viajes";
    }

    private void cargarDatosFormulario(Model model, Long usuarioId) {
        model.addAttribute("clientes", clienteRepository.findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(usuarioId));
        model.addAttribute("choferes", choferRepository.findAllByUsuarioIdOrderByActivoDescNombreAsc(usuarioId));
        model.addAttribute("camiones", camionRepository.findAllByUsuarioIdOrderByActivoDescPatenteAsc(usuarioId));
    }

    private Long usuarioId(HttpSession session) {
        return ((AuthService.UsuarioAutenticado) session.getAttribute("usuario")).id();
    }

    @Entity
    @Table(name = "viajes")
    public static class Viaje {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "usuario_id")
        private Long usuarioId;

        @OneToOne
        @JoinColumn(name = "camion_id")
        private Camion camion;

        @OneToOne
        @JoinColumn(name = "chofer_id")
        private Chofer chofer;

        @OneToOne
        @JoinColumn(name = "cliente_id")
        private Cliente cliente;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate fecha;
        private String origen;
        private String destino;
        private Double kilometros;
        private Double litrosCombustible;
        private Double precioCombustible;
        // Se conserva el nombre de columna anterior para no perder los valores ya almacenados.
        @Column(name = "monto_cobrado")
        private Double ingresoBruto;

        @Column(name = "porcentaje_pago_chofer")
        private Double porcentajePagoChofer = 15.0;

        @Column(nullable = false)
        private boolean activo = true;

        public Viaje(){}

        public Viaje(Camion camion, Chofer chofer, Cliente cliente, LocalDate fecha, String origen, String destino, Double kilometros, Double precioCombustible, Double ingresoBruto) {
            this.camion = camion;
            this.chofer = chofer;
            this.cliente = cliente;
            this.fecha = fecha;
            this.origen = origen;
            this.destino = destino;
            this.kilometros = kilometros;
            this.precioCombustible = precioCombustible;
            this.ingresoBruto = ingresoBruto;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getUsuarioId() {
            return usuarioId;
        }

        public void setUsuarioId(Long usuarioId) {
            this.usuarioId = usuarioId;
        }

        public Chofer getChofer() {
            return chofer;
        }

        public void setChofer(Chofer chofer) {
            this.chofer = chofer;
        }

        public Cliente getCliente() {
            return cliente;
        }

        public void setCliente(Cliente cliente) {
            this.cliente = cliente;
        }

        public LocalDate getFecha() {
            return fecha;
        }

        public void setFecha(LocalDate fecha) {
            this.fecha = fecha;
        }

        public String getOrigen() {
            return origen;
        }

        public void setOrigen(String origen) {
            this.origen = origen;
        }

        public String getDestino() {
            return destino;
        }

        public void setDestino(String destino) {
            this.destino = destino;
        }

        public Double getKilometros() {
            return kilometros;
        }

        public void setKilometros(Double kilometros) {
            this.kilometros = kilometros;
        }

        public Double getLitrosCombustible() {
            return litrosCombustible;
        }

        public void setLitrosCombustible(Double litrosCombustible) {
            this.litrosCombustible = litrosCombustible;
        }

        /**
         * Consumo expresado en litros cada 100 km: litros / (kilómetros / 100).
         */
        @Transient
        public Double getConsumoCombustible() {
            if (litrosCombustible == null || kilometros == null || kilometros <= 0) {
                return null;
            }
            return litrosCombustible / (kilometros / 100.0);
        }

        /**
         * Importe a pagar al chofer según el porcentaje seleccionado del ingreso bruto.
         */
        @Transient
        public Double getGastoChofer() {
            return ingresoBruto == null ? null : ingresoBruto * (getPorcentajePagoChofer() / 100.0);
        }

        public Double getPorcentajePagoChofer() {
            return porcentajePagoChofer == null ? 15.0 : porcentajePagoChofer;
        }

        public void setPorcentajePagoChofer(Double porcentajePagoChofer) {
            this.porcentajePagoChofer = porcentajePagoChofer;
        }

        public Double getPrecioCombustible() {
            return precioCombustible;
        }

        public void setPrecioCombustible(Double precioCombustible) {
            this.precioCombustible = precioCombustible;
        }

        public Camion getCamion() {
            return camion;
        }

        public void setCamion(Camion camion) {
            this.camion = camion;
        }

        public Double getIngresoBruto() {
            return ingresoBruto;
        }

        public void setIngresoBruto(Double ingresoBruto) {
            this.ingresoBruto = ingresoBruto;
        }

        public boolean isActivo() {
            return activo;
        }

        public void setActivo(boolean activo) {
            this.activo = activo;
        }
    }
}
