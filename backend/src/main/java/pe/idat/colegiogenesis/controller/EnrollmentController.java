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
import pe.idat.colegiogenesis.dto.EnrollmentRequest;
import pe.idat.colegiogenesis.dto.EnrollmentResponse;
import pe.idat.colegiogenesis.security.AuthorizationUtils;
import pe.idat.colegiogenesis.service.EnrollmentService;

@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasAnyRole('ADMIN','PROFESOR','ESTUDIANTE')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) { this.service = service; }

    @GetMapping
    public List<EnrollmentResponse> findAll(Authentication authentication) {
        if (AuthorizationUtils.hasRole(authentication, "ADMIN")) return service.findAll();
        if (AuthorizationUtils.hasRole(authentication, "PROFESOR")) {
            return service.findForTeacher(authentication.getName());
        }
        return service.findForStudent(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EnrollmentResponse> create(@Valid @RequestBody EnrollmentRequest request) {
        EnrollmentResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/matriculas/" + created.idMatricula())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EnrollmentResponse update(@PathVariable Integer id, @Valid @RequestBody EnrollmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
