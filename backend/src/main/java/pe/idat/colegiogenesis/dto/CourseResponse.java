package pe.idat.colegiogenesis.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CourseResponse(
    @JsonProperty("id_curso") Integer idCurso,
    @JsonProperty("id_seccion") Integer idSeccion,
    @JsonProperty("nombre_seccion") String nombreSeccion,
    String nombre,
    String descripcion,
    Boolean estado,
    @JsonProperty("fecha_creacion") LocalDateTime fechaCreacion
) {
}
