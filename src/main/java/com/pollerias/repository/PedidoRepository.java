package com.pollerias.repository;

import com.pollerias.entity.Pedido;
import com.pollerias.entity.enums.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findFirstByEmpresaIdAndLocalIdAndMesaIdAndEstadoInOrderByFechaHoraDesc(
            Long empresaId,
            Long localId,
            Long mesaId,
            Collection<EstadoPedido> estados
    );

    Optional<Pedido> findByIdAndEmpresaIdAndLocalId(
            Long id,
            Long empresaId,
            Long localId
    );

    List<Pedido> findByEmpresaIdAndEstadoAndFechaHoraBetween(
            Long empresaId,
            EstadoPedido estado,
            LocalDateTime inicio,
            LocalDateTime fin
    );

    List<Pedido> findByEmpresaIdAndLocalIdAndEstadoAndFechaHoraBetween(
            Long empresaId,
            Long localId,
            EstadoPedido estado,
            LocalDateTime inicio,
            LocalDateTime fin
    );

    // Pedidos listos que todavía no fueron entregados.
    List<Pedido> findByEmpresaIdAndLocalIdAndEstadoAndEntregadoFalseOrderByFechaHoraAsc(
            Long empresaId,
            Long localId,
            EstadoPedido estado
    );
}