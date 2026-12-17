package com.tecnoservicio.controller;
import com.tecnoservicio.model.*;
import com.tecnoservicio.service.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class OrdenController {
    @FXML private TextField numeroOrden,costoEstimado,costoDefinitivo;
    @FXML private TextArea descripcionProblema;
    @FXML private ComboBox<Equipo> equipo,fEquipo;
    @FXML private ComboBox<Tecnico> tecnico,fTecnico;
    @FXML private ComboBox<String> tipoMantenimiento,estado,fTipo,fEstado;
    @FXML private DatePicker fechaSolicitud,fechaFinalizacion,desde,hasta;
    @FXML private TableView<Orden> table;
    @FXML private Label result;
    private final MantenimientoService service=new MantenimientoService();
    @FXML private void initialize(){
        Ui.col(table,"Orden",95,Orden::getNumeroOrden);Ui.col(table,"Equipo",190, o->o.getEquipo().getCodigoInventario()+" / "+o.getEquipo().getModelo());
        Ui.col(table,"Técnico",140,o->o.getTecnico().getNombre());Ui.col(table,"Estado",100,Orden::getEstado);Ui.col(table,"Tipo",100,Orden::getTipoMantenimiento);
        Ui.col(table,"Solicitud",105,Orden::getFechaSolicitud);Ui.col(table,"Finalización",105,Orden::getFechaFinalizacion);
        Ui.col(table,"Estimado C$",105,Orden::getCostoEstimado);Ui.col(table,"Definitivo C$",105,Orden::getCostoDefinitivo);Ui.col(table,"Problema",250,Orden::getDescripcionProblema);
        estado.getItems().setAll(MantenimientoService.ESTADOS);fEstado.getItems().setAll(MantenimientoService.ESTADOS);
        tipoMantenimiento.getItems().setAll(MantenimientoService.TIPOS);fTipo.getItems().setAll(MantenimientoService.TIPOS);
        try{var eq=service.equipos(null,null,null);equipo.getItems().setAll(eq);fEquipo.getItems().setAll(eq);
            var tec=service.tecnicos(null,null);tecnico.getItems().setAll(tec);fTecnico.getItems().setAll(tec);
        }catch(Exception e){Ui.error(e);}
        table.getSelectionModel().selectedItemProperty().addListener((obs,old,item)->{if(item!=null)cargar(item);});nuevo();buscar();
    }
    private void cargar(Orden o){
        numeroOrden.setText(o.getNumeroOrden());equipo.setValue(equipo.getItems().stream().filter(x->x.getId().equals(o.getEquipo().getId())).findFirst().orElse(null));
        tecnico.setValue(tecnico.getItems().stream().filter(x->x.getId().equals(o.getTecnico().getId())).findFirst().orElse(null));
        fechaSolicitud.setValue(o.getFechaSolicitud());fechaFinalizacion.setValue(o.getFechaFinalizacion());tipoMantenimiento.setValue(o.getTipoMantenimiento());estado.setValue(o.getEstado());
        descripcionProblema.setText(o.getDescripcionProblema());costoEstimado.setText(o.getCostoEstimado().toPlainString());costoDefinitivo.setText(o.getCostoDefinitivo()==null?"":o.getCostoDefinitivo().toPlainString());
    }
    @FXML private void buscar(){try{Ui.results(table,result,service.ordenes(fEquipo.getValue(),fTecnico.getValue(),fEstado.getValue(),fTipo.getValue(),desde.getValue(),hasta.getValue()));}catch(Exception e){Ui.error(e);}}
    @FXML private void limpiarFiltros(){fEquipo.setValue(null);fTecnico.setValue(null);fEstado.setValue(null);fTipo.setValue(null);desde.setValue(null);hasta.setValue(null);buscar();}
    @FXML private void nuevo(){table.getSelectionModel().clearSelection();numeroOrden.clear();equipo.setValue(null);tecnico.setValue(null);fechaSolicitud.setValue(LocalDate.now());fechaFinalizacion.setValue(null);estado.setValue("Pendiente");tipoMantenimiento.setValue("Preventivo");descripcionProblema.clear();costoEstimado.clear();costoDefinitivo.clear();}
    private Orden formulario(Long id){Orden o=new Orden();o.setId(id);o.setNumeroOrden(numeroOrden.getText());o.setEquipo(equipo.getValue());o.setTecnico(tecnico.getValue());o.setFechaSolicitud(fechaSolicitud.getValue());o.setFechaFinalizacion(fechaFinalizacion.getValue());o.setTipoMantenimiento(tipoMantenimiento.getValue());o.setEstado(estado.getValue());o.setDescripcionProblema(descripcionProblema.getText());o.setCostoEstimado(Validacion.dinero(costoEstimado.getText(),"Costo estimado",true));o.setCostoDefinitivo(Validacion.dinero(costoDefinitivo.getText(),"Costo definitivo",false));return o;}
    @FXML private void registrar(){try{service.guardar(formulario(null));nuevo();limpiarFiltros();Ui.info("Orden registrada.");}catch(Exception e){Ui.error(e);}}
    @FXML private void actualizar(){Orden o=table.getSelectionModel().getSelectedItem();if(o==null){Ui.warn("Seleccione una orden.");return;}if(!Ui.confirm("Actualizar",o))return;try{service.guardar(formulario(o.getId()));nuevo();limpiarFiltros();Ui.info("Orden actualizada.");}catch(Exception e){Ui.error(e);}}
    @FXML private void eliminar(){Orden o=table.getSelectionModel().getSelectedItem();if(o==null){Ui.warn("Seleccione una orden.");return;}if(!Ui.confirm("Eliminar",o))return;try{service.eliminar(o);nuevo();limpiarFiltros();Ui.info("Orden eliminada.");}catch(Exception e){Ui.error(e);}}
}
