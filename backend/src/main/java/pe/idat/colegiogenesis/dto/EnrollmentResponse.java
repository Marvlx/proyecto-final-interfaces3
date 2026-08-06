package pe.idat.colegiogenesis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EnrollmentResponse(
    @JsonProperty("id_matricula") Integer idMatricula,
    @JsonProperty("id_alumno") Integer idAlumno,
    String alumno,
    @JsonProperty("id_seccion") Integer idSeccion,
    @JsonProperty("seccion") String seccion,
    @JsonProperty("fecha_matricula") LocalDate fechaMatricula,
    Boolean estado
) {
}
