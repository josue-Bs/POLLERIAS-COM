
package com.pollerias.repository;

import com.pollerias.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    List<Inventario> findByEmpresaIdAndLocalIdOrderByInsumoNombreAsc(Long empresaId, Long localId);
    Optional<Inventario> findByEmpresaIdAndLocalIdAndInsumoId(Long empresaId, Long localId, Long insumoId);
}