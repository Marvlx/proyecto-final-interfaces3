package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;

public record AssignmentRequest(
    @JsonProperty("id_docente") @NotNull Integer idDocente,
    @JsonProperty("id_curso") @NotNull Integer idCurso,
    Boolean estado
) {
}
