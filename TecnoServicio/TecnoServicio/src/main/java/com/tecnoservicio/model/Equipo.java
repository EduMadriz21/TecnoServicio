package com.tecnoservicio.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name="equipos", schema="mantenimiento")
public class Equipo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id_equipo") private Long id;
    @Column(name="codigo_inventario", nullable=false, length=25, unique=true)
    private String codigoInventario;
    @Column(name="descripcion", nullable=false, length=120)
    private String descripcion;
    @Column(name="marca", nullable=false, length=60)
    private String marca;
    @Column(name="modelo", nullable=false, length=80)
    private String modelo;
    @Column(name="ubicacion", nullable=false, length=100)
    private String ubicacion;
    public Equipo() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public String getCodigoInventario() { return codigoInventario; }
    public void setCodigoInventario(String value) { this.codigoInventario=value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion=value; }
    public String getMarca() { return marca; }
    public void setMarca(String value) { this.marca=value; }
    public String getModelo() { return modelo; }
    public void setModelo(String value) { this.modelo=value; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String value) { this.ubicacion=value; }
    @Override public String toString() { return codigoInventario + " - " + descripcion + " " + marca + " " + modelo; }
}
