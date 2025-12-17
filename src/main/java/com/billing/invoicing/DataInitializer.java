

package com.billing.invoicing;

import com.billing.invoicing.entity.Role;
import com.billing.invoicing.entity.User;
import com.billing.invoicing.repository.IRoleRepository;
import com.billing.invoicing.repository.IUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Configuration
public class DataInitializer {


    @Bean

    public CommandLineRunner initDatabase(IUserRepository userRepository, IRoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {


            Role adminRole = findOrCreateRole(roleRepository, "ROLE_ADMIN");
            Role userRole = findOrCreateRole(roleRepository, "ROLE_USER");


            if (userRepository.findByUsername("admin").isEmpty()) {

                User adminUser = new User();
                adminUser.setUsername("admin");

                String encodedPassword = passwordEncoder.encode("password123");
                adminUser.setPassword(encodedPassword);
                adminUser.setEnabled(true);

                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                adminUser.setRoles(roles);

                userRepository.save(adminUser);

                System.out.println("✅ Usuario 'admin' creado y cifrado (password: password123).");
            }
        };
    }


    private Role findOrCreateRole(IRoleRepository roleRepository, String roleName) {
        Optional<Role> role = roleRepository.findByName(roleName);
        if (role.isEmpty()) {
            Role newRole = new Role(null, roleName);
            return roleRepository.save(newRole);
        }
        return role.get();
    }
}