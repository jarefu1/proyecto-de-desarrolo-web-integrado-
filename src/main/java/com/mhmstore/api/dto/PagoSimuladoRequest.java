package com.mhmstore.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PagoSimuladoRequest(
        @NotBlank(message = "El método de pago es obligatorio")
        @Pattern(
                regexp = "TARJETA|TRANSFERENCIA|BILLETERA",
                message = "Método de pago simulado inválido. Valores permitidos: TARJETA, TRANSFERENCIA o BILLETERA"
        )
        String metodo
) {}
