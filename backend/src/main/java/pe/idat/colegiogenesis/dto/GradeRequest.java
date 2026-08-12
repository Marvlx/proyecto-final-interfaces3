package pe.idat.colegiogenesis.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GradeRequest(
    @JsonProperty("id_curso") @NotNull Integer idCurso,
    @JsonProperty("id_alumno") @NotNull Integer idAlumno,
    @JsonProperty("nombre_evaluacion") @NotBlank @Size(max = 100) String nombreEvaluacion,
    @NotNull @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal calificacion,
    @DecimalMin("0.01") @DecimalMax("100.00") BigDecimal ponderacion
) {
    public GradeRequest {
        if (ponderacion == null) ponderacion = new BigDecimal("33.00");
    }
}
