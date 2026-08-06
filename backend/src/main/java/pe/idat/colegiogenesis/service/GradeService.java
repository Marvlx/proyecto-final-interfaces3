package pe.idat.colegiogenesis.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.idat.colegiogenesis.dto.GradeRequest;
import pe.idat.colegiogenesis.dto.GradeResponse;
import pe.idat.colegiogenesis.exception.BusinessException;
import pe.idat.colegiogenesis.exception.ResourceNotFoundException;
import pe.idat.colegiogenesis.model.Alumno;
import pe.idat.colegiogenesis.model.Curso;
import pe.idat.colegiogenesis.model.NotaCurso;
import pe.idat.colegiogenesis.repository.AsignacionCursoRepository;
import pe.idat.colegiogenesis.repository.MatriculaRepository;
import pe.idat.colegiogenesis.repository.NotaCursoRepository;

@Service
public class GradeService {

    private static final int MAX_GRADES_PER_COURSE = 3;

    private final NotaCursoRepository repository;
    private final AsignacionCursoRepository assignmentRepository;
    private final MatriculaRepository enrollmentRepository;
    private final PeopleService peopleService;
    private final CourseService courseService;

    public GradeService(
        NotaCursoRepository repository,
        AsignacionCursoRepository assignmentRepository,
        MatriculaRepository enrollmentRepository,
        PeopleService peopleService,
        CourseService courseService
    ) {
        this.repository = repository;
        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.peopleService = peopleService;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> findForStudent(String dni) {
        return repository.findByAlumnoUsuarioDni(dni).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> findForTeacher(String dni) {
        List<Integer> courseIds = assignmentRepository.findByDocenteUsuarioDni(dni).stream()
            .filter(item -> Boolean.TRUE.equals(item.getEstado()))
            .map(item -> item.getCurso().getIdCurso())
            .toList();
        if (courseIds.isEmpty()) return List.of();
        return repository.findByCursoIdCursoIn(courseIds).stream().map(this::toResponse).toList();
    }

    @Transactional
    public GradeResponse create(GradeRequest request, String actorDni, boolean admin) {
        NotaCurso grade = new NotaCurso();
        apply(grade, request, actorDni, admin);
        return toResponse(repository.save(grade));
    }

    @Transactional
    public GradeResponse update(Integer id, GradeRequest request, String actorDni, boolean admin) {
        NotaCurso grade = requireGrade(id);
        apply(grade, request, actorDni, admin);
        return toResponse(repository.save(grade));
    }

    @Transactional
    public void delete(Integer id, String actorDni, boolean admin) {
        NotaCurso grade = requireGrade(id);
        assertCoursePermission(grade.getCurso().getIdCurso(), actorDni, admin);
        repository.delete(grade);
    }

    private void apply(NotaCurso grade, GradeRequest request, String actorDni, boolean admin) {
        Curso course = courseService.requireCourse(request.idCurso());
        Alumno student = peopleService.requireStudent(request.idAlumno());
        assertCoursePermission(course.getIdCurso(), actorDni, admin);
        if (!enrollmentRepository.existsByAlumnoIdAlumnoAndSeccionIdSeccionAndEstadoTrue(
            student.getIdAlumno(), course.getSeccion().getIdSeccion())) {
            throw new BusinessException("El alumno no tiene una matricula activa en la seccion del curso.");
        }
        boolean targetChanged = grade.getIdNota() == null ||
            !course.getIdCurso().equals(grade.getCurso().getIdCurso()) ||
            !student.getIdAlumno().equals(grade.getAlumno().getIdAlumno());
        if (targetChanged && repository.countByCursoIdCursoAndAlumnoIdAlumno(
            course.getIdCurso(), student.getIdAlumno()) >= MAX_GRADES_PER_COURSE) {
            throw new BusinessException("Solo se permiten 3 notas por alumno y curso.");
        }
        grade.setCurso(course);
        grade.setAlumno(student);
        grade.setNombreEvaluacion(request.nombreEvaluacion().trim());
        grade.setCalificacion(request.calificacion());
        grade.setPonderacion(request.ponderacion());
    }

    private void assertCoursePermission(Integer courseId, String actorDni, boolean admin) {
        if (!admin && !assignmentRepository.existsByDocenteUsuarioDniAndCursoIdCursoAndEstadoTrue(actorDni, courseId)) {
            throw new BusinessException("Solo puedes registrar notas en tus cursos asignados.");
        }
    }

    private NotaCurso requireGrade(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No encontramos la nota."));
    }

    private GradeResponse toResponse(NotaCurso grade) {
        return new GradeResponse(
            grade.getIdNota(), grade.getCurso().getIdCurso(), grade.getCurso().getNombre(),
            grade.getAlumno().getIdAlumno(),
            grade.getAlumno().getUsuario().getNombre() + " " + grade.getAlumno().getUsuario().getApellido(),
            grade.getNombreEvaluacion(), grade.getCalificacion(), grade.getPonderacion(), grade.getFechaRegistro()
        );
    }
}
