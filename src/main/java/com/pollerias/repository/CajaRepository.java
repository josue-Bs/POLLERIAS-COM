
package com.pollerias.repository;

import com.pollerias.entity.Caja;
import com.pollerias.entity.enums.EstadoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CajaRepository extends JpaRepository<Caja, Long> {
    Optional<Caja> findFirstByEmpresaIdAndLocalIdAndEstadoOrderByFechaAperturaDesc(
            Long empresaId, Long localId, EstadoCaja estado);
    List<Caja> findTop20ByEmpresaIdAndLocalIdOrderByFechaAperturaDesc(Long empresaId, Long localId);
    Optional<Caja> findByIdAndEmpresaIdAndLocalId(Long id, Long empresaId, Long localId);
}