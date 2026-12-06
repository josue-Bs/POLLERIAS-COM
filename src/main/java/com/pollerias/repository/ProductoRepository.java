
package com.pollerias.repository;

import com.pollerias.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByEmpresaIdAndDisponibleTrueOrderByCategoriaNombreAscNombreAsc(Long empresaId);
    List<Producto> findByEmpresaIdOrderByNombreAsc(Long empresaId);
    Optional<Producto> findByIdAndEmpresaId(Long id, Long empresaId);
}