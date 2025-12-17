package com.billing.invoicing.service.impl;

import com.billing.invoicing.dto.InvoiceReportDTO;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ReportService {

    private static final String REPORT_PATH = "reports/invoice_report.jrxml";

    /**
     * Genera un reporte PDF de una factura.
     * @param reportData DTO con los datos de la factura.
     * @return Array de bytes (el PDF generado).
     * @throws JRException Si falla la generación.
     * @throws IOException Si falla la lectura del archivo.
     */
    public byte[] generateInvoiceReport(InvoiceReportDTO reportData) throws JRException, IOException {

        log.info("Iniciando la generación del reporte PDF para la factura ID: {}", reportData.getId());

        // 1. Cargar la plantilla JRXML
        InputStream templateStream = new ClassPathResource(REPORT_PATH).getInputStream();

        // 2. Compilar la plantilla JRXML a JRXML
        JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);

        // 3. Preparar los parámetros de la cabecera (mapear campos del DTO a Jasper)
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("INVOICE_ID", reportData.getId());
        parameters.put("ISSUE_DATE", reportData.getIssueDate().toLocalDate());
        parameters.put("CUSTOMER_NAME", reportData.getCustomerName());
        parameters.put("CUSTOMER_DOC", reportData.getCustomerDocNumber());
        parameters.put("TOTAL", reportData.getTotal());
        // Agrega todos los demás campos de cabecera aquí

        // 4. Preparar la fuente de datos para el detalle (items)
        JRBeanCollectionDataSource itemsDataSource = new JRBeanCollectionDataSource(reportData.getItems());
        parameters.put("ItemsDataSource", itemsDataSource);

        // El nombre "ItemsDataSource" debe coincidir con el nombre de campo
        // usado para el subreporte o tabla en el JRXML.

        // 5. Llenar el reporte (Generar el JasperPrint)
        JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport,
                parameters,
                new JREmptyDataSource() // Usamos un dataSource vacío si los datos de la cabecera van por parámetros
        );

        // 6. Exportar a PDF
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
}
