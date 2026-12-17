package com.tecnoservicio.controller;
import com.tecnoservicio.model.Tecnico;
import com.tecnoservicio.service.MantenimientoService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class TecnicoController {
    @FXML private TextField codigoTecnico, nombre, especialidad, telefono, fNombre, fEspecialidad;
    @FXML private TableView<Tecnico> table;
    @FXML private Label result;
    private final MantenimientoService service=new MantenimientoService();
    @FXML private void initialize() {
        Ui.col(table,"Código técnico",125,Tecnico::getCodigoTecnico);
        Ui.col(table,"Nombre",170,Tecnico::getNombre);
        Ui.col(table,"Especialidad",170,Tecnico::getEspecialidad);
        Ui.col(table,"Teléfono",125,Tecnico::getTelefono);
        table.getSelectionModel().selectedItemProperty().addListener((obs,old,item)->{if(item!=null) cargar(item);}); buscar();
    }
    private void cargar(Tecnico item) {codigoTecnico.setText(item.getCodigoTecnico());nombre.setText(item.getNombre());especialidad.setText(item.getEspecialidad());telefono.setText(item.getTelefono());}
    @FXML private void buscar() {try{Ui.results(table,result,service.tecnicos(fNombre.getText(),fEspecialidad.getText()));}catch(Exception e){Ui.error(e);}}
    @FXML private void limpiarFiltros(){fNombre.clear();fEspecialidad.clear();buscar();}
    @FXML private void nuevo(){table.getSelectionModel().clearSelection();codigoTecnico.clear();nombre.clear();especialidad.clear();telefono.clear();}
    private Tecnico formulario(Long id){ Tecnico item=new Tecnico(); item.setId(id);item.setCodigoTecnico(codigoTecnico.getText());item.setNombre(nombre.getText());item.setEspecialidad(especialidad.getText());item.setTelefono(telefono.getText());return item;}
    @FXML private void registrar(){try{service.guardar(formulario(null));nuevo();limpiarFiltros();Ui.info("Registro creado correctamente.");}catch(Exception e){Ui.error(e);}}
    @FXML private void actualizar(){Tecnico item=table.getSelectionModel().getSelectedItem();if(item==null){Ui.warn("Seleccione un registro.");return;} if(!Ui.confirm("Actualizar",item))return;try{service.guardar(formulario(item.getId()));nuevo();limpiarFiltros();Ui.info("Registro actualizado.");}catch(Exception e){Ui.error(e);}}
    @FXML private void eliminar(){Tecnico item=table.getSelectionModel().getSelectedItem();if(item==null){Ui.warn("Seleccione un registro.");return;}if(!Ui.confirm("Eliminar",item))return;try{service.eliminar(item);nuevo();limpiarFiltros();Ui.info("Registro eliminado.");}catch(Exception e){Ui.error(e);}}
}
