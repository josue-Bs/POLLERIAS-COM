package com.pollerias.service;

import com.pollerias.entity.PagoSuscripcion;
import com.pollerias.entity.Suscripcion;
import com.pollerias.entity.enums.MedioPago;
import com.pollerias.repository.PagoSuscripcionRepository;
import com.pollerias.repository.SuscripcionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PagoSuscripcionService {

    private final PagoSuscripcionRepository pagoRepository;
    private final SuscripcionRepository suscripcionRepository;

    public PagoSuscripcionService(
            PagoSuscripcionRepository pagoRepository,
            SuscripcionRepository suscripcionRepository) {

        this.pagoRepository = pagoRepository;
        this.suscripcionRepository = suscripcionRepository;
    }

    @Transactional(readOnly = true)
    public List<PagoSuscripcion> listarPagos() {
        return pagoRepository.findAllByOrderByFechaHoraDesc();
    }

    public void registrarPago(
            Long suscripcionId,
            BigDecimal monto,
            MedioPago medioPago,
            String referencia) {

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero."
            );
        }

        if (medioPago == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un medio de pago."
            );
        }

        Suscripcion suscripcion = suscripcionRepository
                .findById(suscripcionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La suscripción no existe."
                ));

        PagoSuscripcion pago = new PagoSuscripcion();

        pago.setSuscripcion(suscripcion);
        pago.setEmpresa(suscripcion.getEmpresa());
        pago.setMonto(monto);
        pago.setMedioPago(medioPago);
        pago.setReferencia(
                referencia == null || referencia.isBlank()
                        ? null
                        : referencia.trim()
        );

        pagoRepository.save(pago);
    }
}