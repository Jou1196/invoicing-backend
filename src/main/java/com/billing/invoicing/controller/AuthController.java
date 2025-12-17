package com.billing.invoicing.controller;

import com.billing.invoicing.dto.JwtResponse;
import com.billing.invoicing.dto.LoginRequest;
import com.billing.invoicing.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors; // ¡Necesario para el stream!

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        try {
            // 1. Intentar autenticar al usuario
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            // 2. Si la autenticación es exitosa, obtener los detalles del usuario.
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String username = userDetails.getUsername();

            // *******************************************************************
            // ⭐️ CAMBIO CLAVE 1: Obtener los roles del usuario.
            // *******************************************************************
            List<String> roles = userDetails.getAuthorities().stream()
                    // Mapear cada Authority (rol) a su representación en String (ej: "ROLE_ADMIN")
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            // 3. Generar el JWT
            String jwt = jwtService.generateToken(username);

            // 4. Devolver la respuesta con el token, username y los roles
            // ⚠️ NOTA: Asume que el constructor de JwtResponse ahora acepta la lista de roles.
            return ResponseEntity.ok(new JwtResponse(jwt, "Bearer", username, roles));

        } catch (Exception e) {
            System.err.println("Intento de login fallido: " + e.getMessage());
            return new ResponseEntity<>("Error: Usuario o contraseña inválidos", HttpStatus.UNAUTHORIZED);
        }
    }
}