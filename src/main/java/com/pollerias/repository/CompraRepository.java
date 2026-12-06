
package com.pollerias.repository;

import com.pollerias.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, Long> {
    List<Compra> findTop30ByEmpresaIdAndLocalIdOrderByFechaDesc(Long empresaId, Long localId);
}