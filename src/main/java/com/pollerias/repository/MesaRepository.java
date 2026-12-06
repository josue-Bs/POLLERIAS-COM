package com.pollerias.repository;

import com.pollerias.entity.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    List<Mesa> findByEmpresaIdAndLocalIdOrderByNumeroAsc(Long empresaId, Long localId);

    List<Mesa> findByEmpresaIdAndLocalIdAndActivoTrueOrderByNumeroAsc(Long empresaId, Long localId);

    Optional<Mesa> findByIdAndEmpresaIdAndLocalId(Long id, Long empresaId, Long localId);

    boolean existsByEmpresaIdAndLocalIdAndNumero(Long empresaId, Long localId, Integer numero);

    boolean existsByEmpresaIdAndLocalIdAndNumeroAndIdNot(Long empresaId, Long localId, Integer numero, Long id);
}