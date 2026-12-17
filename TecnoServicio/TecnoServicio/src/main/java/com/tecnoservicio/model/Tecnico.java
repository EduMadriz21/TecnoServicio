package com.tecnoservicio.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name="tecnicos", schema="mantenimiento")
public class Tecnico {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id_tecnico") private Long id;
    @Column(name="codigo_tecnico", nullable=false, length=25, unique=true)
    private String codigoTecnico;
    @Column(name="nombre", nullable=false, length=100)
    private String nombre;
    @Column(name="especialidad", nullable=false, length=100)
    private String especialidad;
    @Column(name="telefono", nullable=false, length=25)
    private String telefono;
    public Tecnico() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public String getCodigoTecnico() { return codigoTecnico; }
    public void setCodigoTecnico(String value) { this.codigoTecnico=value; }
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre=value; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String value) { this.especialidad=value; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String value) { this.telefono=value; }
    @Override public String toString() { return codigoTecnico + " - " + nombre; }
}
