package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.AssignmentRequest;
import pe.idat.colegiogenesis.dto.AssignmentResponse;
import pe.idat.colegiogenesis.exception.BusinessException;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.AsignacionCurso;
import pe.idat.colegiogenesis.repository.AsignacionCursoRepository;

@Service
public class AssignmentService {

    private final AsignacionCursoRepository repository;
    private final PeopleService peopleService;
    private final CourseService courseService;

    public AssignmentService(
        AsignacionCursoRepository repository,
        PeopleService peopleService,
        CourseService courseService
    ) {
        this.repository = repository;
        this.peopleService = peopleService;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> findForTeacher(String dni) {
        return repository.findByDocenteUsuarioDni(dni).stream().map(this::toResponse).toList();
    }

    @Transactional
    public AssignmentResponse create(AssignmentRequest request) {
        if (repository.existsByDocenteIdDocenteAndCursoIdCurso(request.idDocente(), request.idCurso())) {
            throw new BusinessException("El docente ya esta asignado a ese curso.");
        }
        AsignacionCurso assignment = new AsignacionCurso();
        apply(assignment, request);
        return toResponse(repository.save(assignment));
    }

    @Transactional
    public AssignmentResponse update(Integer id, AssignmentRequest request) {
        AsignacionCurso assignment = requireAssignment(id);
        boolean changed = !assignment.getDocente().getIdDocente().equals(request.idDocente()) ||
            !assignment.getCurso().getIdCurso().equals(request.idCurso());
        if (changed && repository.existsByDocenteIdDocenteAndCursoIdCurso(request.idDocente(), request.idCurso())) {
            throw new BusinessException("El docente ya esta asignado a ese curso.");
        }
        apply(assignment, request);
        return toResponse(repository.save(assignment));
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(requireAssignment(id));
    }

    private void apply(AsignacionCurso assignment, AssignmentRequest request) {
        assignment.setDocente(peopleService.requireTeacher(request.idDocente()));
        assignment.setCurso(courseService.requireCourse(request.idCurso()));
        assignment.setEstado(request.estado() == null || request.estado());
    }

    private AsignacionCurso requireAssignment(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos la asignacion."));
    }

    private AssignmentResponse toResponse(AsignacionCurso assignment) {
        return new AssignmentResponse(
            assignment.getIdAsignacion(), assignment.getDocente().getIdDocente(),
            assignment.getDocente().getUsuario().getNombre() + " " + assignment.getDocente().getUsuario().getApellido(),
            assignment.getCurso().getIdCurso(), assignment.getCurso().getNombre(),
            assignment.getEstado(), assignment.getFechaAsignacion()
        );
    }
}
