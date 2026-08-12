package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
    @JsonProperty("id_alumno") @NotNull Integer idAlumno,
    @JsonProperty("id_seccion") @NotNull Integer idSeccion,
    Boolean estado
) {
}
