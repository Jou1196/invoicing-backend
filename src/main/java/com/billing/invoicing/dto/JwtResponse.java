// Archivo: com.billing.invoicing.dto/JwtResponse.java

package com.billing.invoicing.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer"; // Tipo estándar para JWT
    private String username;
    private List<String> roles;

    // Si estás usando Lombok, el constructor AllArgsConstructor se encarga de esto.
    /*
    public JwtResponse(String token, String type, String username, List<String> roles) {
        this.token = token;
        this.type = type;
        this.username = username;
        this.roles = roles;
    }
    */
}