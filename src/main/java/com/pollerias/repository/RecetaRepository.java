
package com.pollerias.repository;

import com.pollerias.entity.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<Receta, Long> {
    List<Receta> findByEmpresaIdOrderByProductoNombreAsc(Long empresaId);
    Optional<Receta> findByProductoIdAndEmpresaId(Long productoId, Long empresaId);
    Optional<Receta> findByIdAndEmpresaId(Long id, Long empresaId);
}