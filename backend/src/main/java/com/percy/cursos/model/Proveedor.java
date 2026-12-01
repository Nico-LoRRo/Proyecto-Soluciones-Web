package com.percy.cursos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Proveedores y distribuidores de bebidas (Backus, licores, insumos).
 */
@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ruc_dni", unique = true, nullable = false, length = 20)
    private String rucDni;

    @Column(name = "razon_social", nullable = false, length = 120)
    private String razonSocial;

    @Column(length = 25)
    private String telefono;

    @Column(length = 100)
    private String email;

    @Column(length = 150)
    private String direccion;

    @Column(name = "contacto_nombre", length = 100)
    private String contactoNombre;

    public Proveedor() {}

    public Proveedor(String rucDni, String razonSocial, String telefono, String email, String contactoNombre) {
        this.rucDni = rucDni;
        this.razonSocial = razonSocial;
        this.telefono = telefono;
        this.email = email;
        this.contactoNombre = contactoNombre;
    }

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
