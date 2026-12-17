package com.tecnoservicio.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name="ordenes_mantenimiento", schema="mantenimiento")
public class Orden {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id_orden") private Long id;
    @Column(name="numero_orden", nullable=false, length=25, unique=true)
    private String numeroOrden;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="id_equipo", nullable=false)
    private Equipo equipo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="id_tecnico", nullable=false)
    private Tecnico tecnico;
    @Column(name="fecha_solicitud", nullable=false)
    private LocalDate fechaSolicitud;
    @Column(name="tipo_mantenimiento", nullable=false, length=15)
    private String tipoMantenimiento;
    @Column(name="descripcion_problema", nullable=false, length=500)
    private String descripcionProblema;
    @Column(name="estado", nullable=false, length=15)
    private String estado;
    @Column(name="costo_estimado", nullable=false, precision=12, scale=2)
    private BigDecimal costoEstimado;
    @Column(name="fecha_finalizacion", nullable=true)
    private LocalDate fechaFinalizacion;
    @Column(name="costo_definitivo", nullable=true, precision=12, scale=2)
    private BigDecimal costoDefinitivo;
    public Orden() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public String getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(String value) { this.numeroOrden=value; }
    public Equipo getEquipo() { return equipo; }
    public void setEquipo(Equipo value) { this.equipo=value; }
    public Tecnico getTecnico() { return tecnico; }
    public void setTecnico(Tecnico value) { this.tecnico=value; }
    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate value) { this.fechaSolicitud=value; }
    public String getTipoMantenimiento() { return tipoMantenimiento; }
    public void setTipoMantenimiento(String value) { this.tipoMantenimiento=value; }
    public String getDescripcionProblema() { return descripcionProblema; }
    public void setDescripcionProblema(String value) { this.descripcionProblema=value; }
    public String getEstado() { return estado; }
    public void setEstado(String value) { this.estado=value; }
    public BigDecimal getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(BigDecimal value) { this.costoEstimado=value; }
    public LocalDate getFechaFinalizacion() { return fechaFinalizacion; }
    public void setFechaFinalizacion(LocalDate value) { this.fechaFinalizacion=value; }
    public BigDecimal getCostoDefinitivo() { return costoDefinitivo; }
    public void setCostoDefinitivo(BigDecimal value) { this.costoDefinitivo=value; }
    @Override public String toString() { return numeroOrden; }
}
