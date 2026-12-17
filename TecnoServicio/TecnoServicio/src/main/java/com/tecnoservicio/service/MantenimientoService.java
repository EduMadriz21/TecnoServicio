package com.tecnoservicio.service;
import com.tecnoservicio.model.*;
import com.tecnoservicio.repository.Repository;
import java.time.LocalDate;
import java.util.*;

public class MantenimientoService {
    public static final List<String> ESTADOS=List.of("Pendiente","En proceso","Finalizada","Cancelada");
    public static final List<String> TIPOS=List.of("Preventivo","Correctivo");
    private final Repository<Equipo> equipos=new Repository<>(Equipo.class);
    private final Repository<Tecnico> tecnicos=new Repository<>(Tecnico.class);
    private final Repository<Orden> ordenes=new Repository<>(Orden.class);
    public List<Equipo> equipos(String codigo,String marca,String ubicacion) {
        Filtro f=new Filtro("from Equipo e where 1=1"); f.texto("e.codigoInventario","codigo",codigo); f.texto("e.marca","marca",marca); f.texto("e.ubicacion","ubicacion",ubicacion);
        return equipos.search(f.hql+" order by e.codigoInventario",f.params);
    }
    public List<Tecnico> tecnicos(String nombre,String especialidad) {
        Filtro f=new Filtro("from Tecnico t where 1=1"); f.texto("t.nombre","nombre",nombre); f.texto("t.especialidad","especialidad",especialidad);
        return tecnicos.search(f.hql+" order by t.codigoTecnico",f.params);
    }
    public List<Orden> ordenes(Equipo equipo,Tecnico tecnico,String estado,String tipo,LocalDate desde,LocalDate hasta) {
        Validacion.fechas(desde,hasta);
        Filtro f=new Filtro("select o from Orden o join fetch o.equipo join fetch o.tecnico where 1=1");
        if(equipo!=null) f.add("o.equipo.id = :equipo","equipo",equipo.getId());
        if(tecnico!=null) f.add("o.tecnico.id = :tecnico","tecnico",tecnico.getId());
        if(estado!=null&&!estado.isBlank()) f.add("o.estado = :estado","estado",estado);
        if(tipo!=null&&!tipo.isBlank()) f.add("o.tipoMantenimiento = :tipo","tipo",tipo);
        if(desde!=null) f.add("o.fechaSolicitud >= :desde","desde",desde);
        if(hasta!=null) f.add("o.fechaSolicitud <= :hasta","hasta",hasta);
        return ordenes.search(f.hql+" order by o.fechaSolicitud desc, o.numeroOrden",f.params);
    }
    public void guardar(Equipo e) {
        e.setCodigoInventario(Validacion.codigo(e.getCodigoInventario(),"Código de inventario")); e.setDescripcion(Validacion.texto(e.getDescripcion(),"Descripción",120));
        e.setMarca(Validacion.texto(e.getMarca(),"Marca",60)); e.setModelo(Validacion.texto(e.getModelo(),"Modelo",80)); e.setUbicacion(Validacion.texto(e.getUbicacion(),"Ubicación",100));
        if(e.getId()==null) equipos.create(e); else equipos.update(e);
    }
    public void guardar(Tecnico t) {
        t.setCodigoTecnico(Validacion.codigo(t.getCodigoTecnico(),"Código técnico")); t.setNombre(Validacion.texto(t.getNombre(),"Nombre",100));
        t.setEspecialidad(Validacion.texto(t.getEspecialidad(),"Especialidad",100)); t.setTelefono(Validacion.telefono(t.getTelefono()));
        if(t.getId()==null) tecnicos.create(t); else tecnicos.update(t);
    }
    public void guardar(Orden o) {
        o.setNumeroOrden(Validacion.codigo(o.getNumeroOrden(),"Número de orden")); o.setDescripcionProblema(Validacion.texto(o.getDescripcionProblema(),"Descripción del problema",500));
        if(o.getEquipo()==null||o.getTecnico()==null||o.getFechaSolicitud()==null) throw new IllegalArgumentException("Equipo, técnico y fecha de solicitud son obligatorios.");
        if(o.getEstado()==null||o.getTipoMantenimiento()==null||!ESTADOS.contains(o.getEstado())||!TIPOS.contains(o.getTipoMantenimiento())) throw new IllegalArgumentException("Seleccione estado y tipo válidos.");
        Validacion.fechas(o.getFechaSolicitud(),o.getFechaFinalizacion()); Validacion.validarDinero(o.getCostoEstimado(),"Costo estimado",true);
        Validacion.validarDinero(o.getCostoDefinitivo(),"Costo definitivo", "Finalizada".equals(o.getEstado()));
        if("Finalizada".equals(o.getEstado())&&o.getFechaFinalizacion()==null) throw new IllegalArgumentException("Una orden finalizada requiere fecha de finalización.");
        if(o.getId()==null) ordenes.create(o); else ordenes.update(o);
    }
    public void eliminar(Equipo e) { equipos.delete(e.getId()); }
    public void eliminar(Tecnico t) { tecnicos.delete(t.getId()); }
    public void eliminar(Orden o) { ordenes.delete(o.getId()); }
    private static class Filtro {
        String hql; final Map<String,Object> params=new LinkedHashMap<>();
        Filtro(String hql){this.hql=hql;}
        void add(String clause,String name,Object value){hql+=" and "+clause;params.put(name,value);}
        void texto(String field,String name,String value){if(value!=null&&!value.isBlank()) add("locate(lower(:"+name+"), lower("+field+")) > 0",name,value.trim());}
    }
}
