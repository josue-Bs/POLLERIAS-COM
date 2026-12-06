package com.pollerias.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "planes")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioMensual;

    // null significa ilimitado
    private Integer limiteLocales;

    // null significa ilimitado
    private Integer limiteUsuarios;

    @Column(nullable = false)
    private boolean inventarioCompleto;

    @Column(nullable = false)
    private boolean reportesAvanzados;

    @Column(nullable = false, length = 50)
    private String nivelSoporte;

    @Column(nullable = false)
    private boolean activo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(BigDecimal precioMensual) {
        this.precioMensual = precioMensual;
    }

    public Integer getLimiteLocales() {
        return limiteLocales;
    }

    public void setLimiteLocales(Integer limiteLocales) {
        this.limiteLocales = limiteLocales;
    }

    public Integer getLimiteUsuarios() {
        return limiteUsuarios;
    }

    public void setLimiteUsuarios(Integer limiteUsuarios) {
        this.limiteUsuarios = limiteUsuarios;
    }

    public boolean isInventarioCompleto() {
        return inventarioCompleto;
    }

    public void setInventarioCompleto(boolean inventarioCompleto) {
        this.inventarioCompleto = inventarioCompleto;
    }

    public boolean isReportesAvanzados() {
        return reportesAvanzados;
    }

    public void setReportesAvanzados(boolean reportesAvanzados) {
        this.reportesAvanzados = reportesAvanzados;
    }

    public String getNivelSoporte() {
        return nivelSoporte;
    }

    public void setNivelSoporte(String nivelSoporte) {
        this.nivelSoporte = nivelSoporte;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}