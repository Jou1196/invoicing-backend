package com.billing.invoicing.events;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class InvoiceCreatedEvent {

    private Long invoiceId;
    private Long customerId;
    private String customerEmail;
    private LocalDateTime issueDate;
    private String status;
    private double totalAmount; // Usamos double/float para simplificar el DTO
}
