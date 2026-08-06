package pe.idat.colegiogenesis.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import pe.idat.colegiogenesis.config.OpenApiConfig;
import pe.idat.colegiogenesis.dto.GradeRequest;
import pe.idat.colegiogenesis.dto.GradeResponse;
import pe.idat.colegiogenesis.security.AuthorizationUtils;
import pe.idat.colegiogenesis.service.GradeService;

@RestController
@RequestMapping("/api/notas")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class GradeController {

    private final GradeService service;

    public GradeController(GradeService service) { this.service = service; }

    @GetMapping
    public List<GradeResponse> findAll(Authentication authentication) {
        if (AuthorizationUtils.hasRole(authentication, "ADMIN")) return service.findAll();
        if (AuthorizationUtils.hasRole(authentication, "PROFESOR")) {
            return service.findForTeacher(authentication.getName());
        }
        return service.findForStudent(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROFESOR')")
    public ResponseEntity<GradeResponse> create(
        @Valid @RequestBody GradeRequest request,
        Authentication authentication
    ) {
        GradeResponse created = service.create(
            request,
            authentication.getName(),
            AuthorizationUtils.hasRole(authentication, "ADMIN")
        );
        return ResponseEntity.created(URI.create("/api/notas/" + created.idNota())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFESOR')")
    public GradeResponse update(
        @PathVariable Integer id,
        @Valid @RequestBody GradeRequest request,
        Authentication authentication
    ) {
        return service.update(
            id,
            request,
            authentication.getName(),
            AuthorizationUtils.hasRole(authentication, "ADMIN")
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFESOR')")
    public ResponseEntity<Void> delete(@PathVariable Integer id, Authentication authentication) {
        service.delete(
            id,
            authentication.getName(),
            AuthorizationUtils.hasRole(authentication, "ADMIN")
        );
        return ResponseEntity.noContent().build();
    }
}
