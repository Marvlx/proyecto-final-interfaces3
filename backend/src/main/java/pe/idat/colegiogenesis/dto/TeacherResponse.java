package pe.idat.colegiogenesis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TeacherResponse(
    @JsonProperty("id_docente") Integer idDocente,
    @JsonProperty("id_usuario") Integer idUsuario,
    String dni,
    String nombre,
    String especialidad,
    @JsonProperty("grado_academico") String gradoAcademico,
    String telefono
) {
}
