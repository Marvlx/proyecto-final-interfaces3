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
import pe.idat.colegiogenesis.dto.AssignmentRequest;
import pe.idat.colegiogenesis.dto.AssignmentResponse;
import pe.idat.colegiogenesis.security.AuthorizationUtils;
import pe.idat.colegiogenesis.service.AssignmentService;

@RestController
@RequestMapping("/api/asignaciones")
@PreAuthorize("hasAnyRole('ADMIN','PROFESOR')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) { this.service = service; }

    @GetMapping
    public List<AssignmentResponse> findAll(Authentication authentication) {
        return AuthorizationUtils.hasRole(authentication, "ADMIN")
            ? service.findAll()
            : service.findForTeacher(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssignmentResponse> create(@Valid @RequestBody AssignmentRequest request) {
        AssignmentResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/asignaciones/" + created.idAsignacion())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AssignmentResponse update(@PathVariable Integer id, @Valid @RequestBody AssignmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
