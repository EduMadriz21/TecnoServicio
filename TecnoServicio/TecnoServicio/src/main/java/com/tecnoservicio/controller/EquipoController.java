package com.tecnoservicio.controller;
import com.tecnoservicio.model.Equipo;
import com.tecnoservicio.service.MantenimientoService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class EquipoController {
    @FXML private TextField codigoInventario, descripcion, marca, modelo, ubicacion, fCodigoInventario, fMarca, fUbicacion;
    @FXML private TableView<Equipo> table;
    @FXML private Label result;
    private final MantenimientoService service=new MantenimientoService();
    @FXML private void initialize() {
        Ui.col(table,"Código de inventario",125,Equipo::getCodigoInventario);
        Ui.col(table,"Descripción",170,Equipo::getDescripcion);
        Ui.col(table,"Marca",125,Equipo::getMarca);
        Ui.col(table,"Modelo",125,Equipo::getModelo);
        Ui.col(table,"Ubicación",170,Equipo::getUbicacion);
        table.getSelectionModel().selectedItemProperty().addListener((obs,old,item)->{if(item!=null) cargar(item);}); buscar();
    }
    private void cargar(Equipo item) {codigoInventario.setText(item.getCodigoInventario());descripcion.setText(item.getDescripcion());marca.setText(item.getMarca());modelo.setText(item.getModelo());ubicacion.setText(item.getUbicacion());}
    @FXML private void buscar() {try{Ui.results(table,result,service.equipos(fCodigoInventario.getText(),fMarca.getText(),fUbicacion.getText()));}catch(Exception e){Ui.error(e);}}
    @FXML private void limpiarFiltros(){fCodigoInventario.clear();fMarca.clear();fUbicacion.clear();buscar();}
    @FXML private void nuevo(){table.getSelectionModel().clearSelection();codigoInventario.clear();descripcion.clear();marca.clear();modelo.clear();ubicacion.clear();}
    private Equipo formulario(Long id){ Equipo item=new Equipo(); item.setId(id);item.setCodigoInventario(codigoInventario.getText());item.setDescripcion(descripcion.getText());item.setMarca(marca.getText());item.setModelo(modelo.getText());item.setUbicacion(ubicacion.getText());return item;}
    @FXML private void registrar(){try{service.guardar(formulario(null));nuevo();limpiarFiltros();Ui.info("Registro creado correctamente.");}catch(Exception e){Ui.error(e);}}
    @FXML private void actualizar(){Equipo item=table.getSelectionModel().getSelectedItem();if(item==null){Ui.warn("Seleccione un registro.");return;} if(!Ui.confirm("Actualizar",item))return;try{service.guardar(formulario(item.getId()));nuevo();limpiarFiltros();Ui.info("Registro actualizado.");}catch(Exception e){Ui.error(e);}}
    @FXML private void eliminar(){Equipo item=table.getSelectionModel().getSelectedItem();if(item==null){Ui.warn("Seleccione un registro.");return;}if(!Ui.confirm("Eliminar",item))return;try{service.eliminar(item);nuevo();limpiarFiltros();Ui.info("Registro eliminado.");}catch(Exception e){Ui.error(e);}}
}
