
package com.pollerias.repository;

import com.pollerias.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByEmpresaIdAndActivaTrueOrderByNombreAsc(Long empresaId);
    List<Categoria> findByEmpresaIdOrderByNombreAsc(Long empresaId);
    Optional<Categoria> findByIdAndEmpresaId(Long id, Long empresaId);
}