package pe.idat.colegiogenesis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank @Pattern(regexp = "\\d{8}") String dni,
    @NotBlank @Size(min = 6, max = 64) String password
) {
}
