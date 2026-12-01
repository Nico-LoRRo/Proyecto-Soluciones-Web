package com.percy.cursos.dto;

import jakarta.validation.constraints.NotBlank;

public class ProveedorDTO {

    private Integer id;

    @NotBlank(message = "El RUC o DNI del proveedor es obligatorio")
    private String rucDni;

    @NotBlank(message = "La razón social es obligatoria")
    private String razonSocial;

    private String telefono;
    private String email;
    private String direccion;
    private String contactoNombre;

    public ProveedorDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRucDni() { return rucDni; }
    public void setRucDni(String rucDni) { this.rucDni = rucDni; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getContactoNombre() { return contactoNombre; }
    public void setContactoNombre(String contactoNombre) { this.contactoNombre = contactoNombre; }
}
