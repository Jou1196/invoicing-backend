package com.billing.invoicing.controller;

import com.billing.invoicing.entity.Customer;
import com.billing.invoicing.service.ICustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Class CustomerController
 */
@CrossOrigin(origins = "http://localhost:4200", methods = { RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS })
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Clientes", description = "Gestión de la información de los Clientes")
public class CustomerController {

    @Autowired
    ICustomerService customerService;


    @GetMapping
    @Operation(summary = "Listar todos los Clientes")
    public ResponseEntity<Page<Customer>> findAllPaged(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {

        Page<Customer> customersPage = customerService.findAllCustomers(keyword, pageable);
        return ResponseEntity.ok(customersPage);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Customer> findById(@PathVariable Long id) {
        Customer customer = customerService.findCustomerById(id);
        return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
    }


    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {

        Customer newCustomer = customerService.saveCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCustomer);
    }


    @PutMapping
    public ResponseEntity<Customer> updateCustomer(@RequestBody Customer customer) {
        // Usa el método del servicio para actualizar.
        Customer updatedCustomer = customerService.saveCustomer(customer);
        return ResponseEntity.ok(updatedCustomer);
    }

    // 4. ELIMINAR (DELETE)
    // DELETE http://localhost:8080/api/customers/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build(); // Respuesta 204 No Content
    }

}
