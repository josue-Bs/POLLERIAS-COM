
package com.pollerias.repository;

import com.pollerias.entity.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findByEmpresaIdAndEstadoOrderByFechaHoraDesc(Long empresaId, String estado);
    long countByEmpresaIdAndEstado(Long empresaId, String estado);
    Optional<Alerta> findByIdAndEmpresaId(Long id, Long empresaId);
}