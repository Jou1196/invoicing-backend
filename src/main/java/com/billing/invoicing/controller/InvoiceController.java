package com.billing.invoicing.controller;


import com.billing.invoicing.entity.Invoice;
import com.billing.invoicing.entity.InvoiceItem;
import com.billing.invoicing.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.billing.invoicing.entity.*;
import com.billing.invoicing.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;


@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "http://localhost:4200")
public class InvoiceController {

    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final int DECIMAL_SCALE = 2;

    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private ICustomerRepository customerRepository;
    @Autowired private IProviderRepository providerRepository;
    @Autowired private IProductRepository productRepository;

    @GetMapping
    public List<Invoice> getAll() { return invoiceRepository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getById(@PathVariable Long id) {
        return invoiceRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional // Asegura que todo se guarde o nada se guarde (incluyendo stock)
    public ResponseEntity<Invoice> create(@RequestBody Invoice invoice) {


        Customer customer = customerRepository.findById(invoice.getCustomer().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found."));

        Provider provider = providerRepository.findById(invoice.getProvider().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider not found."));


        invoice.setCustomer(customer);
        invoice.setProvider(provider);
        invoice.setIssueDate(LocalDateTime.now());
        invoice.setStatus("CREATED");

        BigDecimal totalSubtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;


        for (InvoiceItem item : invoice.getItems()) {

            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found."));

            if (product.getStock() < item.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Insufficient stock for product: " + product.getName());
            }

            // a. Asignar datos del producto
            item.setProduct(product);
            item.setInvoice(invoice);
            item.setUnitPrice(product.getPrice().setScale(DECIMAL_SCALE, ROUNDING_MODE));
            item.setTaxRate(product.getTaxRate().setScale(DECIMAL_SCALE, ROUNDING_MODE));

            // b. Calcular subtotal de línea
            BigDecimal quantity = new BigDecimal(item.getQuantity());
            BigDecimal lineSubtotal = item.getUnitPrice().multiply(quantity).setScale(DECIMAL_SCALE, ROUNDING_MODE);

            // c. Calcular impuesto de línea
            BigDecimal lineTax = lineSubtotal.multiply(item.getTaxRate()).setScale(DECIMAL_SCALE, ROUNDING_MODE);

            // d. Calcular total de línea (Subtotal + Impuesto)
            BigDecimal lineTotal = lineSubtotal.add(lineTax).setScale(DECIMAL_SCALE, ROUNDING_MODE);

            item.setLineTotal(lineTotal); // Guardamos el total de la línea


            totalSubtotal = totalSubtotal.add(lineSubtotal);
            totalTax = totalTax.add(lineTax);


            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }


        invoice.setSubtotal(totalSubtotal);
        invoice.setTaxTotal(totalTax);
        invoice.setTotal(totalSubtotal.add(totalTax).setScale(DECIMAL_SCALE, ROUNDING_MODE));


        Invoice savedInvoice = invoiceRepository.save(invoice);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedInvoice);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found."));


        for (InvoiceItem item : invoice.getItems()) {
            Product product = item.getProduct();
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
        invoiceRepository.delete(invoice);
        return ResponseEntity.noContent().build();
    }
}
