package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.CourseRequest;
import pe.idat.colegiogenesis.dto.CourseResponse;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Curso;
import pe.idat.colegiogenesis.model.Seccion;
import pe.idat.colegiogenesis.repository.AsignacionCursoRepository;
import pe.idat.colegiogenesis.repository.CursoRepository;

@Service
public class CourseService {

    private final CursoRepository cursoRepository;
    private final AsignacionCursoRepository assignmentRepository;
    private final SectionService sectionService;

    public CourseService(
        CursoRepository cursoRepository,
        AsignacionCursoRepository assignmentRepository,
        SectionService sectionService
    ) {
        this.cursoRepository = cursoRepository;
        this.assignmentRepository = assignmentRepository;
        this.sectionService = sectionService;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return cursoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findForTeacher(String dni) {
        return assignmentRepository.findByDocenteUsuarioDni(dni).stream()
            .filter(item -> Boolean.TRUE.equals(item.getEstado()))
            .map(item -> item.getCurso())
            .distinct()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Integer id) {
        return toResponse(requireCourse(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Curso course = new Curso();
        apply(course, request);
        return toResponse(cursoRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Integer id, CourseRequest request) {
        Curso course = requireCourse(id);
        apply(course, request);
        return toResponse(cursoRepository.save(course));
    }

    @Transactional
    public void delete(Integer id) {
        cursoRepository.delete(requireCourse(id));
    }

    public Curso requireCourse(Integer id) {
        return cursoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos el curso."));
    }

    private void apply(Curso course, CourseRequest request) {
        Seccion section = sectionService.requireSection(request.idSeccion());
        course.setSeccion(section);
        course.setNombre(request.nombre().trim());
        course.setDescripcion(request.descripcion() == null ? "" : request.descripcion().trim());
        course.setEstado(request.estado() == null || request.estado());
    }

    private CourseResponse toResponse(Curso course) {
        return new CourseResponse(
            course.getIdCurso(), course.getSeccion().getIdSeccion(),
            course.getSeccion().getNombreSeccion(), course.getNombre(), course.getDescripcion(),
            course.getEstado(), course.getFechaCreacion()
        );
    }
}
