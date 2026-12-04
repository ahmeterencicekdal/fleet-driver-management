package com.sau.backend.controller;

import com.sau.backend.model.Driver;
import com.sau.backend.repository.DriverRepository;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class PdfController {

    @Autowired
    DriverRepository driverRepository;

    @GetMapping(value = "/api/pdf/drivers", produces = "application/pdf")
    public ResponseEntity<byte[]> generatePdf() throws Exception {
        List<Driver> drivers = driverRepository.findAll();
        JRBeanCollectionDataSource ds = new JRBeanCollectionDataSource(drivers);
        InputStream template = getClass().getResourceAsStream("/reports/drivers.jrxml");
        JasperReport report = JasperCompileManager.compileReport(template);
        JasperPrint print = JasperFillManager.fillReport(report, new HashMap<>(), ds);
        byte[] pdf = JasperExportManager.exportReportToPdf(print);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=drivers.pdf")
                .body(pdf);
    }
}