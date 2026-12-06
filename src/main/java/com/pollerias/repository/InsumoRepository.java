
package com.pollerias.repository;

import com.pollerias.entity.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    List<Insumo> findByEmpresaIdOrderByNombreAsc(Long empresaId);
    Optional<Insumo> findByIdAndEmpresaId(Long id, Long empresaId);
}