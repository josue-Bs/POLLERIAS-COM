
package com.pollerias.repository;

import com.pollerias.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    List<Auditoria> findTop50ByEmpresaIdOrderByFechaHoraDesc(Long empresaId);
}