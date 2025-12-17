package com.billing.invoicing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceReportDTO {

    // Cabecera
    private Long id;
    private LocalDateTime issueDate;
    private String status;
    private BigDecimal subtotal;
    private BigDecimal taxTotal;
    private BigDecimal total;

    // Cliente
    private String customerName;
    private String customerDocNumber;
    private String customerAddress;

    // Detalle de Ítems (Subreporte o Colección)
    private List<ItemReportDTO> items;
}
