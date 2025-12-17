package com.billing.invoicing.repository;

import com.billing.invoicing.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface ICustomerRepository extends JpaRepository<Customer, Long> {

    // Método para buscar por nombre o número de documento con paginación
    @Query("SELECT c FROM Customer c WHERE " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.docNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Customer> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
