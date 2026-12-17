package com.tecnoservicio.controller;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.util.function.Function;
import java.sql.SQLException;

final class Ui {
    private Ui() {}
    static <T> void col(TableView<T> table,String label,double width,Function<T,?> getter) {
        TableColumn<T,String> c=new TableColumn<>(label); c.setPrefWidth(width);
        c.setCellValueFactory(v -> {Object value=getter.apply(v.getValue());return new ReadOnlyStringWrapper(value==null?"—":value.toString());}); table.getColumns().add(c);
    }
    static boolean confirm(String operation,Object entity) {
        Alert a=new Alert(Alert.AlertType.CONFIRMATION,operation+": "+entity+". ¿Desea continuar?",ButtonType.OK,ButtonType.CANCEL);
        a.setTitle("Confirmar operación");a.setHeaderText(operation);return a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK;
    }
    static void info(String msg){alert(Alert.AlertType.INFORMATION,msg);}
    static void warn(String msg){alert(Alert.AlertType.WARNING,msg);}
    static void error(Throwable ex){
        if(ex instanceof IllegalArgumentException){warn(ex.getMessage());return;}
        for(Throwable c=ex;c!=null;c=c.getCause()) if(c instanceof SQLException sql){
            String code=sql.getSQLState();
            if("23503".equals(code)){alert(Alert.AlertType.ERROR,"El registro está relacionado con una orden o referencia existente. No se guardaron cambios.");return;}
            if("23505".equals(code)){alert(Alert.AlertType.ERROR,"El código o número ya existe. No se guardaron cambios.");return;}
            if("23514".equals(code)||"23502".equals(code)){alert(Alert.AlertType.ERROR,"Los datos incumplen una restricción de la base. No se guardaron cambios.");return;}
        }
        ex.printStackTrace(); alert(Alert.AlertType.ERROR,"No se pudo completar la operación. Revise la conexión y la consola. "+(ex.getMessage()==null?"":ex.getMessage()));
    }
    static void alert(Alert.AlertType type,String msg){Alert a=new Alert(type);a.setTitle("TecnoServicio");a.setHeaderText(null);a.setContentText(msg);a.getDialogPane().setPrefWidth(470);a.showAndWait();}
    static <T> void results(TableView<T> table,Label label,java.util.List<T> list){table.getItems().setAll(list);label.setText(list.isEmpty()?"No se encontraron coincidencias":list.size()+" registros encontrados");}
}
