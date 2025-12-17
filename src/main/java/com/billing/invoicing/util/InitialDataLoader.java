

package com.billing.invoicing.util;

import com.billing.invoicing.entity.Role;
import com.billing.invoicing.entity.User;
import com.billing.invoicing.repository.IRoleRepository;
import com.billing.invoicing.repository.IUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional; // ⬅️ IMPORTANTE

import java.util.Set;

@Configuration
@Transactional
public class InitialDataLoader {

    @Bean
    public CommandLineRunner loadData(IUserRepository userRepository, IRoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {



            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN"))); // Cambiado ID a null/0 si usas autoincremento
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER"))); // Cambiado ID a null/0 si usas autoincremento


            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setEnabled(true);
                admin.setRoles(Set.of(adminRole, userRole));
                userRepository.save(admin);


            } else {

                User admin = userRepository.findByUsername("admin").get();
                admin.setPassword(passwordEncoder.encode("123456"));
                userRepository.save(admin);

            }
        };
    }
}