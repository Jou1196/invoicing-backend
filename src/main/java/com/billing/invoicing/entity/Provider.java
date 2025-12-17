package com.billing.invoicing.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "providers") // 🚨 Mapeo a la tabla 'providers'
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "tax_id", nullable = false, unique = true, length = 50)
    private String taxId;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "address")
    private String address;
}
