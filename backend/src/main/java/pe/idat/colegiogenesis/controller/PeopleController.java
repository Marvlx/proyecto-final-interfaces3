package pe.idat.colegiogenesis.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import pe.idat.colegiogenesis.config.OpenApiConfig;
import pe.idat.colegiogenesis.dto.StudentResponse;
import pe.idat.colegiogenesis.dto.TeacherResponse;
import pe.idat.colegiogenesis.service.PeopleService;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class PeopleController {

    private final PeopleService service;

    public PeopleController(PeopleService service) { this.service = service; }

    @GetMapping("/docentes")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeacherResponse> teachers() { return service.teachers(); }

    @GetMapping("/alumnos")
    @PreAuthorize("hasAnyRole('ADMIN','PROFESOR')")
    public List<StudentResponse> students() { return service.students(); }
}
