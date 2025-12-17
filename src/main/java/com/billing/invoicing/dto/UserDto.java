package com.billing.invoicing.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data // <-- ¡ESTA ES LA CLAVE!
@NoArgsConstructor
public class UserDto {
    private String username;
    private String password;
}
