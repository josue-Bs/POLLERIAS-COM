
package com.pollerias.repository;

import com.pollerias.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByCajaIdOrderByFechaHoraDesc(Long cajaId);
    List<Pago> findByPedidoId(Long pedidoId);
}