package com.tecnoservicio;
import com.tecnoservicio.config.HibernateUtil;
import com.tecnoservicio.model.*;
import com.tecnoservicio.service.*;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.io.File;
import java.nio.file.Files;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class IntegracionTest {
 private final MantenimientoService service=new MantenimientoService();
 @BeforeAll static void disponible(){Assumptions.assumeTrue("1".equals(System.getenv("TECNOSERVICIO_IT")),"Habilite TECNOSERVICIO_IT=1 para las pruebas reales.");}
 @AfterAll static void cerrar(){HibernateUtil.close();}
 @Test void datosFiltrosYReporte() throws Exception {
   assertTrue(service.equipos(null,null,null).size()>=10);
   assertTrue(service.tecnicos(null,null).size()>=10);
   assertTrue(service.ordenes(null,null,null,null,null,null).size()>=50);
   var e=service.equipos("EQ-001","Dell","Administración");assertEquals(1,e.size());
   assertEquals(1,service.equipos("EQ-001",null,null).size());assertTrue(service.equipos(null,"Dell",null).size()>=2);assertFalse(service.equipos(null,null,"Ventas").isEmpty());
   assertEquals(1,service.tecnicos("Carlos","Hardware").size());assertFalse(service.tecnicos("Carlos",null).isEmpty());assertFalse(service.tecnicos(null,"Redes").isEmpty());
   var all=service.ordenes(null,null,null,null,null,null);var o=all.getFirst();
   var match=service.ordenes(o.getEquipo(),o.getTecnico(),o.getEstado(),o.getTipoMantenimiento(),o.getFechaSolicitud(),o.getFechaSolicitud());assertTrue(match.stream().anyMatch(x->x.getId().equals(o.getId())));
   assertTrue(service.ordenes(null,null,"Finalizada",null,null,null).stream().allMatch(x->x.getEstado().equals("Finalizada")));
   assertFalse(service.ordenes(o.getEquipo(),null,null,null,null,null).isEmpty());assertFalse(service.ordenes(null,o.getTecnico(),null,null,null,null).isEmpty());assertFalse(service.ordenes(null,null,null,o.getTipoMantenimiento(),null,null).isEmpty());
   assertFalse(service.ordenes(null,null,null,null,o.getFechaSolicitud(),o.getFechaSolicitud()).isEmpty());
   assertTrue(service.equipos("NO-EXISTE-123",null,null).isEmpty());
   assertThrows(IllegalArgumentException.class,()->service.ordenes(null,null,null,null,LocalDate.of(2026,12,2),LocalDate.of(2026,12,1)));
   ReporteService report=new ReporteService();var print=report.generar();assertFalse(print.getPages().isEmpty());
   File pdf=new File("docs/reporte_mantenimiento.pdf");report.exportar(print,pdf);assertTrue(Files.size(pdf.toPath())>1000);
 }
 @Test void crudIntegridadYRollback(){
   String code="TEST-"+UUID.randomUUID().toString().substring(0,8);
   Equipo e=new Equipo();e.setCodigoInventario(code);e.setDescripcion("Equipo temporal");e.setMarca("Prueba");e.setModelo("A");e.setUbicacion("Laboratorio");
   Tecnico t=new Tecnico();t.setCodigoTecnico(code);t.setNombre("Técnico temporal");t.setEspecialidad("Hardware");t.setTelefono("88888888");
   Orden o=new Orden();o.setNumeroOrden(code);o.setEquipo(e);o.setTecnico(t);o.setFechaSolicitud(LocalDate.of(2026,12,1));o.setTipoMantenimiento("Correctivo");o.setDescripcionProblema("Prueba temporal");o.setEstado("Pendiente");o.setCostoEstimado(new BigDecimal("100"));
   try {
     service.guardar(e);service.guardar(t);assertNotNull(e.getId());assertNotNull(t.getId());
     e.setModelo("B");service.guardar(e);assertEquals("B",service.equipos(code,null,null).getFirst().getModelo());
     t.setEspecialidad("Redes");service.guardar(t);assertEquals(1,service.tecnicos("Técnico temporal","Redes").stream().filter(x->x.getId().equals(t.getId())).count());
     service.guardar(o);assertNotNull(o.getId());
     assertThrows(RuntimeException.class,()->service.eliminar(e));assertThrows(RuntimeException.class,()->service.eliminar(t));
     assertEquals(1,service.equipos(code,null,null).size());assertEquals(1,service.ordenes(e,t,null,null,null,null).size());
     o.setEstado("Finalizada");assertThrows(IllegalArgumentException.class,()->service.guardar(o));
     assertEquals("Pendiente",service.ordenes(e,t,null,null,null,null).getFirst().getEstado());
     o.setFechaFinalizacion(o.getFechaSolicitud().plusDays(1));o.setCostoDefinitivo(new BigDecimal("120"));service.guardar(o);
     assertEquals("Finalizada",service.ordenes(e,t,null,null,null,null).getFirst().getEstado());
   } finally {
     if(o.getId()!=null) service.eliminar(o);
     if(t.getId()!=null) service.eliminar(t);
     if(e.getId()!=null) service.eliminar(e);
   }
   assertTrue(service.equipos(code,null,null).isEmpty());assertTrue(service.ordenes(e,t,null,null,null,null).isEmpty());
 }
}
