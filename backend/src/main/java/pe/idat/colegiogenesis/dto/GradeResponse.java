package pe.idat.colegiogenesis.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GradeResponse(
    @JsonProperty("id_nota") Integer idNota,
    @JsonProperty("id_curso") Integer idCurso,
    String curso,
    @JsonProperty("id_alumno") Integer idAlumno,
    String alumno,
    @JsonProperty("nombre_evaluacion") String nombreEvaluacion,
    BigDecimal calificacion,
    BigDecimal ponderacion,
    @JsonProperty("fecha_registro") LocalDateTime fechaRegistro
) {
}
