package pe.idat.colegiogenesis.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AssignmentResponse(
    @JsonProperty("id_asignacion") Integer idAsignacion,
    @JsonProperty("id_docente") Integer idDocente,
    @JsonProperty("docente") String docente,
    @JsonProperty("id_curso") Integer idCurso,
    @JsonProperty("curso") String curso,
    Boolean estado,
    @JsonProperty("fecha_asignacion") LocalDateTime fechaAsignacion
) {
}
