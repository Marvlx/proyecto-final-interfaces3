package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SectionRequest(
    @JsonProperty("nombre_seccion") @NotBlank @Size(max = 50) String nombreSeccion,
    @JsonProperty("periodo_academico") @NotBlank @Size(max = 20) String periodoAcademico,
    @JsonProperty("capacidad_maxima") @NotNull @Min(1) @Max(80) Integer capacidadMaxima,
    Boolean estado
) {
}
