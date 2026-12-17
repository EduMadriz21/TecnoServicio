package com.tecnoservicio.controller;
import com.tecnoservicio.service.ReporteService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import javax.swing.SwingUtilities;
import java.io.File;

public class ReporteController {
    @FXML private Label status;
    private final ReporteService service=new ReporteService();
    @FXML private void visualizar(){try{JasperPrint print=service.generar();SwingUtilities.invokeLater(()->JasperViewer.viewReport(print,false));status.setText("Reporte generado con datos actuales.");}catch(Exception e){Ui.error(e);}}
    @FXML private void exportar(){FileChooser chooser=new FileChooser();chooser.setTitle("Exportar reporte PDF");chooser.setInitialFileName("reporte_mantenimiento.pdf");chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF","*.pdf"));File file=chooser.showSaveDialog(status.getScene().getWindow());if(file==null)return;
        try{if(!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))file=new File(file.getParentFile(),file.getName()+".pdf");service.exportar(service.generar(),file);status.setText("PDF exportado: "+file.getName());Ui.info("Reporte exportado correctamente.");}catch(Exception e){Ui.error(e);}}
}
