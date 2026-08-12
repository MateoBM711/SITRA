package com.sitra.sitra.cheques;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ChequeService {
    private final ChequeRepository chequeRepository;

    public ChequeService(ChequeRepository chequeRepository) {
        this.chequeRepository = chequeRepository;
    }

    public void validarUnicidad(Cheque cheque, Long usuarioId) {
        Map<String, String> errores = new LinkedHashMap<>();
        String numero = normalizarNumero(cheque.getNumero());
        String banco = normalizar(cheque.getBanco());
        cheque.setNumero(numero);
        cheque.setBanco(banco);

        if (numero != null && !numero.isEmpty() && banco != null && !banco.isEmpty()) {
            boolean duplicado = cheque.getId() == null
                    ? chequeRepository.existsByNumeroAndBancoIgnoreCaseAndUsuarioId(numero, banco, usuarioId)
                    : chequeRepository.existsByNumeroAndBancoIgnoreCaseAndUsuarioIdAndIdNot(
                            numero, banco, usuarioId, cheque.getId());

            if (duplicado) {
                errores.put("numero", "Ya existe un cheque con ese número para este banco.");
            }
        }

        if (!errores.isEmpty()) {
            throw new ChequeValidationException(errores);
        }
    }

    @Transactional
    public void actualizarEstadosVencidos() {
        chequeRepository.actualizarDisponiblesVencidos(
                TipoEstado.DISPONIBLE, TipoEstado.VENCIDO, LocalDate.now());
    }

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void actualizarEstadosVencidosDiariamente() {
        actualizarEstadosVencidos();
    }

    public void actualizarEstadoPorVencimiento(Cheque cheque) {
        if (cheque.getEstado() == TipoEstado.DISPONIBLE
                && cheque.getFechaVencimiento() != null
                && cheque.getFechaVencimiento().isBefore(LocalDate.now())) {
            cheque.setEstado(TipoEstado.VENCIDO);
        }
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String normalizarNumero(String numero) {
        String numeroNormalizado = normalizar(numero);
        if (numeroNormalizado != null && numeroNormalizado.matches("\\d{1,8}")) {
            return String.format("%8s", numeroNormalizado).replace(' ', '0');
        }
        return numeroNormalizado;
    }
}
