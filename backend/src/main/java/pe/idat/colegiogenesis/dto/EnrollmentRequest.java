package pe.idat.colegiogenesis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
    @JsonProperty("id_alumno") @NotNull Integer idAlumno,
    @JsonProperty("id_seccion") @NotNull Integer idSeccion,
    @JsonProperty("fecha_matricula") @NotNull LocalDate fechaMatricula,
    Boolean estado
) {
}
