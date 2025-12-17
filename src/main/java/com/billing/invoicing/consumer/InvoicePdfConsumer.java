package com.billing.invoicing.consumer;

import com.billing.invoicing.dto.InvoiceReportDTO;
import com.billing.invoicing.dto.ItemReportDTO;
import com.billing.invoicing.entity.Invoice;
import com.billing.invoicing.entity.InvoiceItem;

import com.billing.invoicing.events.InvoiceCreatedEvent;
import com.billing.invoicing.repository.InvoiceRepository;

import com.billing.invoicing.service.impl.ReportService;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
@Slf4j
public class InvoicePdfConsumer {

    private final InvoiceRepository invoiceRepository;
    private final ReportService reportService;
    // Nota: El InvoiceRepository es necesario aquí para cargar los detalles completos (ítems)

    public InvoicePdfConsumer(InvoiceRepository invoiceRepository, ReportService reportService) {
        this.invoiceRepository = invoiceRepository;
        this.reportService = reportService;
    }

    // El nombre del Bean es 'pdfGeneratorConsumer' y se usará en application.yml
    @Bean
    @Transactional(readOnly = true) // Solo lectura, no modificamos la base de datos
    public Consumer<InvoiceCreatedEvent> pdfGeneratorConsumer() {
        return event -> {
            log.info("--- CONSUMIDOR PDF: Generando PDF para Factura ID: {} ---", event.getInvoiceId());

            // 1. Cargar la entidad completa (con los ítems relacionados)
            Invoice invoice = invoiceRepository.findById(event.getInvoiceId())
                    .orElse(null);

            if (invoice == null) {
                log.error("Factura no encontrada para generar PDF. ID: {}", event.getInvoiceId());
                return;
            }

            // 2. Mapear la entidad JPA al DTO del Reporte
            List<ItemReportDTO> itemsDTO = invoice.getItems().stream()
                    .map(this::mapItemToDTO)
                    .collect(Collectors.toList());

            InvoiceReportDTO reportData = InvoiceReportDTO.builder()
                    .id(invoice.getId())
                    .issueDate(invoice.getIssueDate())
                    .status(invoice.getStatus())
                    .subtotal(invoice.getSubtotal())
                    .taxTotal(invoice.getTaxTotal())
                    .total(invoice.getTotal())
                    .customerName(invoice.getCustomer().getName())
                    .customerDocNumber(invoice.getCustomer().getDocNumber())
                    .customerAddress(invoice.getCustomer().getAddress())
                    .items(itemsDTO)
                    .build();

            try {
                // 3. Generar el PDF
                byte[] pdfBytes = reportService.generateInvoiceReport(reportData);

                // 4. Guardar el archivo generado (Simulación de "envío" o almacenamiento)
                String fileName = "invoice_" + invoice.getId() + ".pdf";
                FileOutputStream fos = new FileOutputStream(fileName);
                fos.write(pdfBytes);
                fos.close();

                log.info("PDF generado exitosamente y guardado como: {}", fileName);

            } catch (JRException | IOException e) {
                log.error("Error al generar o guardar el PDF para la factura ID: {}", invoice.getId(), e);
                // Aquí se podría publicar un evento de error o reintentar
            }
        };
    }

    private ItemReportDTO mapItemToDTO(InvoiceItem item) {
        return ItemReportDTO.builder()
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .taxRate(item.getTaxRate())
                .lineTotal(item.getLineTotal())
                .build();
    }
}
