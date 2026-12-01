package com.percy.cursos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class PinLoginRequest {

    @NotBlank(message = "El PIN es obligatorio")
    @Pattern(regexp = "^[0-9]{4}$", message = "El PIN debe tener exactamente 4 dígitos numéricos")
    private String pin;

    public PinLoginRequest() {}

    public PinLoginRequest(String pin) {
        this.pin = pin;
    }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
}
