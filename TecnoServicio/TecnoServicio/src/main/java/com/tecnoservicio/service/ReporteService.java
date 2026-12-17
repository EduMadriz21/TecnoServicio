package com.tecnoservicio.service;
import com.tecnoservicio.model.Orden;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import java.io.*;
import java.util.*;

public class ReporteService {
    public JasperPrint generar() throws JRException, IOException {
        List<Orden> ordenes=new ArrayList<>(new MantenimientoService().ordenes(null,null,null,null,null,null));
        ordenes.sort(Comparator.comparing((Orden o)->o.getTecnico().getCodigoTecnico()).thenComparing(Orden::getFechaSolicitud).thenComparing(Orden::getNumeroOrden));
        Collection<Map<String,?>> filas=new ArrayList<>();
        for(Orden o:ordenes){Map<String,Object> m=new HashMap<>();m.put("orden",o.getNumeroOrden());m.put("equipo",o.getEquipo().getCodigoInventario()+" / "+o.getEquipo().getModelo());m.put("tecnico",o.getTecnico().getCodigoTecnico()+" - "+o.getTecnico().getNombre());m.put("tipo",o.getTipoMantenimiento());m.put("estado",o.getEstado());m.put("solicitud",o.getFechaSolicitud().toString());m.put("finalizacion",o.getFechaFinalizacion()==null?"—":o.getFechaFinalizacion().toString());m.put("estimado",o.getCostoEstimado());m.put("definitivo",o.getCostoDefinitivo());filas.add(m);}
        Map<String,Object> params=new HashMap<>();
        for(String estado:MantenimientoService.ESTADOS)params.put(switch(estado){case "Pendiente"->"PENDIENTES";case "En proceso"->"EN_PROCESO";case "Finalizada"->"FINALIZADAS";default->"CANCELADAS";},ordenes.stream().filter(o->estado.equals(o.getEstado())).count());
        try(InputStream jrxml=getClass().getResourceAsStream("/reports/mantenimiento.jrxml")){
            if(jrxml==null)throw new IOException("No se encontró mantenimiento.jrxml");
            JasperReport report=JasperCompileManager.compileReport(jrxml);
            return JasperFillManager.fillReport(report,params,new JRMapCollectionDataSource(filas));
        }
    }
    public void exportar(JasperPrint print,File file)throws JRException{JasperExportManager.exportReportToPdfFile(print,file.getAbsolutePath());}
}
