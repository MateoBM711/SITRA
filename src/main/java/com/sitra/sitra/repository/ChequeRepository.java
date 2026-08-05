package com.sitra.sitra.repository;


import com.sitra.sitra.model.Cheque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChequeRepository extends JpaRepository<Cheque, Long> {
    List<Cheque> findByUsuarioId(Long usuarioId);
    Optional<Cheque> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByNumeroAndBancoIgnoreCaseAndUsuarioId(String numero, String banco, Long usuarioId);
    boolean existsByNumeroAndBancoIgnoreCaseAndUsuarioIdAndIdNot(String numero, String banco, Long usuarioId, Long id);
}
