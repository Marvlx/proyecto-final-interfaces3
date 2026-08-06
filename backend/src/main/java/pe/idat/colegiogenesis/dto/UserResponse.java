package pe.idat.colegiogenesis.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UserResponse(
    @JsonProperty("id_usuario") Integer idUsuario,
    String dni,
    String nombre,
    String apellido,
    String email,
    Boolean estado,
    @JsonProperty("fecha_creacion") LocalDateTime fechaCreacion,
    String rol,
    @JsonProperty("id_docente") Integer idDocente,
    String especialidad,
    @JsonProperty("grado_academico") String gradoAcademico,
    String telefono,
    @JsonProperty("id_alumno") Integer idAlumno,
    @JsonProperty("dni_apoderado") String dniApoderado,
    @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento
) {
}
