package com.tecnoservicio.controller;
import javafx.fxml.*;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;
import javafx.scene.Parent;

public class MainController {
    @FXML private StackPane content;
    @FXML private Button btnEquipos,btnTecnicos,btnOrdenes,btnReportes;
    @FXML private void initialize(){ordenes();}
    private void show(String view,Button active){
        try{Parent node=FXMLLoader.load(getClass().getResource("/fxml/"+view+".fxml"));content.getChildren().setAll(node);
            for(Button b:new Button[]{btnEquipos,btnTecnicos,btnOrdenes,btnReportes}) b.getStyleClass().remove("nav-active"); active.getStyleClass().add("nav-active");
        }catch(Exception e){Ui.error(e);}
    }
    @FXML private void equipos(){show("equipos",btnEquipos);}
    @FXML private void tecnicos(){show("tecnicos",btnTecnicos);}
    @FXML private void ordenes(){show("ordenes",btnOrdenes);}
    @FXML private void reportes(){show("reportes",btnReportes);}
}
