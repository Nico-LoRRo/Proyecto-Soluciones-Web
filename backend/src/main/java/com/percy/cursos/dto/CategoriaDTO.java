package com.percy.cursos.dto;

import jakarta.validation.constraints.NotBlank;

public class CategoriaDTO {

    private Integer id;

    @NotBlank(message = "El nombre de categoría es obligatorio")
    private String nombre;

    private String descripcion;
    private Boolean activo = true;
    // BARRA | COCINA. Sin valor por defecto en el DTO: al crear se asume BARRA; al actualizar,
    // si un cliente no lo envía se conserva la estación actual (no se resetea COCINA a BARRA)
    private String estacion;

    public CategoriaDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public String getEstacion() { return estacion; }
    public void setEstacion(String estacion) { this.estacion = estacion; }
}
