package pe.idat.colegiogenesis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(
    @NotBlank @Pattern(regexp = "\\d{8}") String dni,
    @NotBlank @Size(max = 100) String nombre,
    @NotBlank @Size(max = 100) String apellido,
    @NotBlank @Email @Size(max = 150) String email,
    @Size(min = 6, max = 64) String password,
    @JsonProperty("rol") @NotBlank @Pattern(regexp = "ADMIN|PROFESOR|ESTUDIANTE") String rol,
    Boolean estado,
    @Size(max = 150) String especialidad,
    @JsonProperty("grado_academico") @Size(max = 100) String gradoAcademico,
    @Pattern(regexp = "^$|[0-9+ -]{7,20}") String telefono,
    @JsonProperty("dni_apoderado") @Pattern(regexp = "^$|\\d{8}") String dniApoderado,
    @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento
) {
}
