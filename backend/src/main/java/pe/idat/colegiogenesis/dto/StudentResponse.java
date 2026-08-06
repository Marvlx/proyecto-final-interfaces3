package pe.idat.colegiogenesis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StudentResponse(
    @JsonProperty("id_alumno") Integer idAlumno,
    @JsonProperty("id_usuario") Integer idUsuario,
    String dni,
    String nombre,
    @JsonProperty("dni_apoderado") String dniApoderado,
    String telefono,
    @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento
) {
}
