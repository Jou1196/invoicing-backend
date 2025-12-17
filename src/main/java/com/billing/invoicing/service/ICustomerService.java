package com.billing.invoicing.service;


import com.billing.invoicing.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;

public interface ICustomerService {
    // LECTURA (READ)
    // 1. Listar todos (ya lo tienes)
    List<Customer> findAllCustomers();
    // 2. Obtener un cliente por ID
    Customer findCustomerById(Long id);
    // 3. Obtener listado con Paginación y Búsqueda (NUEVO)
    Page<Customer> findAllCustomers(String keyword, Pageable pageable);

    // CREAR y ACTUALIZAR (CREATE / UPDATE)
    Customer saveCustomer(Customer customer);

    // ELIMINAR (DELETE)
    void deleteCustomer(Long id);
}
