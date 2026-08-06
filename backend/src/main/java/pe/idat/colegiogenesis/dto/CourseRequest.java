package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
    @JsonProperty("id_seccion") @NotNull Integer idSeccion,
    @NotBlank @Size(max = 150) String nombre,
    @Size(max = 2000) String descripcion,
    Boolean estado
) {
}
