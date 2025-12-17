// Archivo: com.billing.invoicing.dto/LoginRequest.java

package com.billing.invoicing.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// @Data genera automáticamente getters, setters, toString, equals y hashCode.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    // Estos nombres de campo deben coincidir con las claves del JSON enviado por el cliente.
    private String username;
    private String password;
}