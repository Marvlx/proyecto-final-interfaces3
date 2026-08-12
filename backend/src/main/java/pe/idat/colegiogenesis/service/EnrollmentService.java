package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.EnrollmentRequest;
import pe.idat.colegiogenesis.dto.EnrollmentResponse;
import pe.idat.colegiogenesis.exception.BusinessException;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Matricula;
import pe.idat.colegiogenesis.model.Seccion;
import pe.idat.colegiogenesis.repository.AsignacionCursoRepository;
import pe.idat.colegiogenesis.repository.MatriculaRepository;

@Service
public class EnrollmentService {

    private final MatriculaRepository repository;
    private final AsignacionCursoRepository assignmentRepository;
    private final PeopleService peopleService;
    private final SectionService sectionService;

    public EnrollmentService(
        MatriculaRepository repository,
        AsignacionCursoRepository assignmentRepository,
        PeopleService peopleService,
        SectionService sectionService
    ) {
        this.repository = repository;
        this.assignmentRepository = assignmentRepository;
        this.peopleService = peopleService;
        this.sectionService = sectionService;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findForStudent(String dni) {
        return repository.findByAlumnoUsuarioDni(dni).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findForTeacher(String dni) {
        List<Integer> sectionIds = assignmentRepository.findByDocenteUsuarioDni(dni).stream()
            .filter(item -> Boolean.TRUE.equals(item.getEstado()))
            .map(item -> item.getCurso().getSeccion().getIdSeccion())
            .distinct()
            .toList();
        if (sectionIds.isEmpty()) return List.of();
        return repository.findBySeccionIdSeccionInAndEstadoTrue(sectionIds).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public EnrollmentResponse create(EnrollmentRequest request) {
        if (repository.existsByAlumnoIdAlumnoAndSeccionIdSeccion(request.idAlumno(), request.idSeccion())) {
            throw new BusinessException("El alumno ya cuenta con una matricula en esa seccion.");
        }
        Matricula enrollment = new Matricula();
        apply(enrollment, request);
        return toResponse(repository.save(enrollment));
    }

    @Transactional
    public EnrollmentResponse update(Integer id, EnrollmentRequest request) {
        Matricula enrollment = requireEnrollment(id);
        boolean changed = !enrollment.getAlumno().getIdAlumno().equals(request.idAlumno()) ||
            !enrollment.getSeccion().getIdSeccion().equals(request.idSeccion());
        if (changed && repository.existsByAlumnoIdAlumnoAndSeccionIdSeccion(request.idAlumno(), request.idSeccion())) {
            throw new BusinessException("El alumno ya cuenta con una matricula en esa seccion.");
        }
        apply(enrollment, request);
        return toResponse(repository.save(enrollment));
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(requireEnrollment(id));
    }

    private void apply(Matricula enrollment, EnrollmentRequest request) {
        Seccion section = sectionService.requireSection(request.idSeccion());
        boolean active = request.estado() == null || request.estado();
        boolean newlyActive = active && (enrollment.getIdMatricula() == null || !Boolean.TRUE.equals(enrollment.getEstado()));
        if (newlyActive && repository.countBySeccionIdSeccionAndEstadoTrue(section.getIdSeccion()) >= section.getCapacidadMaxima()) {
            throw new BusinessException("La seccion alcanzo su capacidad maxima.");
        }
        enrollment.setAlumno(peopleService.requireStudent(request.idAlumno()));
        enrollment.setSeccion(section);
        enrollment.setEstado(active);
    }

    private Matricula requireEnrollment(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos la matricula."));
    }

    private EnrollmentResponse toResponse(Matricula enrollment) {
        return new EnrollmentResponse(
            enrollment.getIdMatricula(), enrollment.getAlumno().getIdAlumno(),
            enrollment.getAlumno().getUsuario().getNombre() + " " + enrollment.getAlumno().getUsuario().getApellido(),
            enrollment.getSeccion().getIdSeccion(), enrollment.getSeccion().getNombreSeccion(),
            enrollment.getFechaMatricula(), enrollment.getEstado()
        );
    }
}
