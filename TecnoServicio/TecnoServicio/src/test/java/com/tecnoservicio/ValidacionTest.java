package com.tecnoservicio;
import com.tecnoservicio.service.Validacion;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class ValidacionTest {
 @Test void codigos(){assertEquals("EQ-001",Validacion.codigo(" EQ-001 ","Código"));assertThrows(IllegalArgumentException.class,()->Validacion.codigo("EQ 001","Código"));}
 @Test void telefonos(){assertEquals("8888-8888",Validacion.telefono("8888-8888"));assertThrows(IllegalArgumentException.class,()->Validacion.telefono("abc"));}
 @Test void costos(){assertEquals(new BigDecimal("120.50"),Validacion.dinero("120.50","Costo",true));assertNull(Validacion.dinero("","Costo",false));assertThrows(IllegalArgumentException.class,()->Validacion.dinero("-1","Costo",true));assertThrows(IllegalArgumentException.class,()->Validacion.dinero("3.123","Costo",true));}
 @Test void fechas(){LocalDate d=LocalDate.of(2026,10,1);assertDoesNotThrow(()->Validacion.fechas(d,d));assertThrows(IllegalArgumentException.class,()->Validacion.fechas(d,d.minusDays(1)));}
}
