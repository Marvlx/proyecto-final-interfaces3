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
import pe.idat.colegiogenesis.dto.CourseRequest;
import pe.idat.colegiogenesis.dto.CourseResponse;
import pe.idat.colegiogenesis.security.AuthorizationUtils;
import pe.idat.colegiogenesis.service.CourseService;

@RestController
@RequestMapping("/api/cursos")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public List<CourseResponse> findAll(Authentication authentication) {
        return AuthorizationUtils.hasRole(authentication, "PROFESOR")
            ? service.findForTeacher(authentication.getName())
            : service.findAll();
    }

    @GetMapping("/{id}")
    public CourseResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        CourseResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/cursos/" + created.idCurso())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourseResponse update(@PathVariable Integer id, @Valid @RequestBody CourseRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
