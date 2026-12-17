package com.tecnoservicio;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import com.tecnoservicio.config.HibernateUtil;

public class TecnoServicioApp extends Application {
    @Override public void start(Stage stage) throws Exception {
        try { HibernateUtil.factory(); }
        catch(RuntimeException ex){ex.printStackTrace();new Alert(Alert.AlertType.ERROR,"No fue posible conectar con PostgreSQL. Revise DB_URL, DB_USER, DB_PASSWORD y ejecute los scripts SQL.").showAndWait();return;}
        Scene scene=new Scene(FXMLLoader.load(getClass().getResource("/fxml/main.fxml")),1280,780);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        stage.setTitle("TecnoServicio | Gestión de mantenimiento");stage.setMinWidth(1080);stage.setMinHeight(680);stage.setScene(scene);stage.show();
    }
    @Override public void stop(){HibernateUtil.close();}
    public static void main(String[] args){launch(args);}
}
