
package com.pollerias.repository;

import com.pollerias.entity.Comanda;
import com.pollerias.entity.enums.EstadoComanda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ComandaRepository extends JpaRepository<Comanda, Long> {
    Optional<Comanda> findByPedidoId(Long pedidoId);
    Optional<Comanda> findByIdAndEmpresaIdAndLocalId(Long id, Long empresaId, Long localId);
    List<Comanda> findByEmpresaIdAndLocalIdAndEstadoInOrderByPrioridadDescFechaHoraAsc(
            Long empresaId, Long localId, Collection<EstadoComanda> estados);
}