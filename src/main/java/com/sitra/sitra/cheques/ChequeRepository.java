package com.sitra.sitra.cheques;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

@Repository
public interface ChequeRepository extends JpaRepository<Cheque, Long> {
    List<Cheque> findByUsuarioId(Long usuarioId);
    Optional<Cheque> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByNumeroAndBancoIgnoreCaseAndUsuarioId(String numero, String banco, Long usuarioId);
    boolean existsByNumeroAndBancoIgnoreCaseAndUsuarioIdAndIdNot(String numero, String banco, Long usuarioId, Long id);

    @Modifying
    @Query("update Cheque cheque set cheque.estado = :estadoVencido " +
           "where cheque.estado = :estadoDisponible and cheque.fechaVencimiento < :fecha")
    int actualizarDisponiblesVencidos(@Param("estadoDisponible") TipoEstado estadoDisponible,
                                      @Param("estadoVencido") TipoEstado estadoVencido,
                                      @Param("fecha") LocalDate fecha);
}
