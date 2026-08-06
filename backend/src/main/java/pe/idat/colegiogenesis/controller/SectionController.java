package pe.idat.colegiogenesis.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
import pe.idat.colegiogenesis.dto.SectionRequest;
import pe.idat.colegiogenesis.dto.SectionResponse;
import pe.idat.colegiogenesis.service.SectionService;

@RestController
@RequestMapping("/api/secciones")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class SectionController {

    private final SectionService service;

    public SectionController(SectionService service) { this.service = service; }

    @GetMapping
    public List<SectionResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public SectionResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SectionResponse> create(@Valid @RequestBody SectionRequest request) {
        SectionResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/secciones/" + created.idSeccion())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SectionResponse update(@PathVariable Integer id, @Valid @RequestBody SectionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
