package com.billing.invoicing.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; // Mapea el campo 'username'

    @Column(name = "password_hash", nullable = false) // Mapea el campo 'password_hash'
    private String password;

    // Mapea el campo 'enabled'
    @Column(nullable = false)
    private Boolean enabled = true;

    // Relación Muchos a Muchos con la tabla 'roles' a través de 'users_roles'
    @ManyToMany(fetch = FetchType.EAGER) // Carga los roles inmediatamente
    @JoinTable(
            name = "users_roles", // Nombre de la tabla pivote
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    // =========================================================
    // IMPLEMENTACIÓN DE USERDETAILS
    // =========================================================

    // 1. Convierte los Roles a GrantedAuthority para Spring Security
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toSet());
    }

    // 2. Mapeo de campos de la tabla:

    // Spring Security necesita el getter de password, lo toma de getPasswordHash()
    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    // 3. Status de la cuenta:

    @Override
    public boolean isEnabled() {
        // Usamos el campo 'enabled' de la tabla 'users'
        return this.enabled;
    }

    // El resto de los métodos se dejan como true por simplicidad
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
