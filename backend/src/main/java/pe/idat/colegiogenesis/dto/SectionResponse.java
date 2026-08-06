package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SectionResponse(
    @JsonProperty("id_seccion") Integer idSeccion,
    @JsonProperty("nombre_seccion") String nombreSeccion,
    @JsonProperty("periodo_academico") String periodoAcademico,
    @JsonProperty("capacidad_maxima") Integer capacidadMaxima,
    Boolean estado,
    @JsonProperty("matriculados") long matriculados
) {
}
