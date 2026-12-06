package com.pollerias.entity;

import com.pollerias.entity.enums.EstadoComanda;
import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "comandas")
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Column(nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoComanda estado = EstadoComanda.RECIBIDO;

    @Column(nullable = false)
    private Integer prioridad = 1;

    private LocalDateTime fechaInicioPrep;

    private LocalDateTime fechaListo;

    // Constructor vacío requerido por JPA
    public Comanda() {
    }

    // Constructor con parámetros
    public Comanda(Empresa empresa, Local local, Pedido pedido) {
        this.empresa = empresa;
        this.local = local;
        this.pedido = pedido;
        this.fechaHora = LocalDateTime.now();
        this.estado = EstadoComanda.RECIBIDO;
        this.prioridad = 1;
    }

    // Iniciar preparación
    public void iniciarPreparacion() {
        this.estado = EstadoComanda.EN_PREPARACION;
        this.fechaInicioPrep = LocalDateTime.now();
    }

    // Marcar comanda como lista
    public void marcarComoLista() {
        this.estado = EstadoComanda.LISTO;
        this.fechaListo = LocalDateTime.now();
    }

    // Calcular minutos transcurridos
    @Transient
    public long getMinutosTranscurridos() {
        LocalDateTime fin =
                (estado == EstadoComanda.LISTO && fechaListo != null)
                ? fechaListo
                : LocalDateTime.now();

        return Math.max(
                0,
                Duration.between(fechaHora, fin).toMinutes()
        );
    }

    // Getters y setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoComanda getEstado() {
        return estado;
    }

    public void setEstado(EstadoComanda estado) {
        this.estado = estado;
    }

    public Integer getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Integer prioridad) {
        this.prioridad = prioridad;
    }

    public LocalDateTime getFechaInicioPrep() {
        return fechaInicioPrep;
    }

    public void setFechaInicioPrep(LocalDateTime fechaInicioPrep) {
        this.fechaInicioPrep = fechaInicioPrep;
    }

    public LocalDateTime getFechaListo() {
        return fechaListo;
    }

    public void setFechaListo(LocalDateTime fechaListo) {
        this.fechaListo = fechaListo;
    }
}