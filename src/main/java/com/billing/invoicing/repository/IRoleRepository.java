package com.billing.invoicing.repository;

import com.billing.invoicing.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {

    // Busca un rol por su nombre (ej: "ROLE_ADMIN")
    Optional<Role> findByName(String name);
}
