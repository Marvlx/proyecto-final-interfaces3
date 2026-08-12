package pe.idat.colegiogenesis.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import pe.idat.colegiogenesis.dto.AssignmentRequest;
import pe.idat.colegiogenesis.dto.AssignmentResponse;
import pe.idat.colegiogenesis.dto.CourseRequest;
import pe.idat.colegiogenesis.dto.CourseResponse;
import pe.idat.colegiogenesis.dto.EnrollmentRequest;
import pe.idat.colegiogenesis.dto.EnrollmentResponse;
import pe.idat.colegiogenesis.dto.GradeRequest;
import pe.idat.colegiogenesis.dto.SectionRequest;
import pe.idat.colegiogenesis.dto.SectionResponse;
import pe.idat.colegiogenesis.dto.UserRequest;
import pe.idat.colegiogenesis.dto.UserResponse;
import pe.idat.colegiogenesis.model.Rol;
import pe.idat.colegiogenesis.repository.RolRepository;
import pe.idat.colegiogenesis.service.AssignmentService;
import pe.idat.colegiogenesis.service.CourseService;
import pe.idat.colegiogenesis.service.EnrollmentService;
import pe.idat.colegiogenesis.service.GradeService;
import pe.idat.colegiogenesis.service.SectionService;
import pe.idat.colegiogenesis.service.UserService;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository roleRepository;
    private final UserService userService;
    private final SectionService sectionService;
    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final GradeService gradeService;

    public DataInitializer(
        RolRepository roleRepository,
        UserService userService,
        SectionService sectionService,
        CourseService courseService,
        AssignmentService assignmentService,
        EnrollmentService enrollmentService,
        GradeService gradeService
    ) {
        this.roleRepository = roleRepository;
        this.userService = userService;
        this.sectionService = sectionService;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
        this.enrollmentService = enrollmentService;
        this.gradeService = gradeService;
    }

    @Override
    public void run(String... args) {
        createRole("ADMIN", "Gestion completa del sistema");
        createRole("PROFESOR", "Consulta de cursos y registro de notas");
        createRole("ESTUDIANTE", "Consulta de matricula y calificaciones");

        ensureUser(new UserRequest(
            "12345678", "Maria", "Torres", "maria.torres@genesis.edu.pe", "Admin123",
            "ADMIN", true, null, null, null, null, null
        ));
        UserResponse mathTeacher = ensureUser(new UserRequest(
            "68125470", "Jorge", "Ramirez", "jorge.ramirez@genesis.edu.pe", "Docente1",
            "PROFESOR", true, "Matematica", "Licenciado en Educacion", "987654321", null, null
        ));
        UserResponse scienceTeacher = ensureUser(new UserRequest(
            "70481635", "Lucia", "Mendoza", "lucia.mendoza@genesis.edu.pe", "Docente2",
            "PROFESOR", true, "Ciencia y Comunicacion", "Magister en Educacion", "986741253", null, null
        ));

        UserResponse ana = ensureUser(new UserRequest(
            "75190346", "Ana", "Paredes", "ana.paredes@genesis.edu.pe", "Alumno1",
            "ESTUDIANTE", true, null, null, "965432187", "45879612", LocalDate.of(2012, 3, 18)
        ));
        UserResponse luis = ensureUser(new UserRequest(
            "73841925", "Luis", "Flores", "luis.flores@genesis.edu.pe", "Alumno2",
            "ESTUDIANTE", true, null, null, "954128763", "41963827", LocalDate.of(2012, 7, 9)
        ));
        UserResponse carla = ensureUser(new UserRequest(
            "76935214", "Carla", "Ruiz", "carla.ruiz@genesis.edu.pe", "Alumno3",
            "ESTUDIANTE", true, null, null, "978542136", "43619785", LocalDate.of(2012, 11, 24)
        ));
        UserResponse diego = ensureUser(new UserRequest(
            "71528469", "Diego", "Salazar", "diego.salazar@genesis.edu.pe", "Alumno4",
            "ESTUDIANTE", true, null, null, "967315842", "48712693", LocalDate.of(2011, 5, 14)
        ));
        UserResponse valeria = ensureUser(new UserRequest(
            "74619382", "Valeria", "Gomez", "valeria.gomez@genesis.edu.pe", "Alumno5",
            "ESTUDIANTE", true, null, null, "951746328", "47281936", LocalDate.of(2011, 9, 2)
        ));

        SectionResponse firstA = ensureSection("1ro A", "2026-II", 30);
        SectionResponse firstB = ensureSection("1ro B", "2026-II", 30);
        SectionResponse secondA = ensureSection("2do A", "2026-II", 30);

        CourseResponse mathematics = ensureCourse(
            firstA.idSeccion(), "Matematica", "Razonamiento, algebra y resolucion de problemas."
        );
        CourseResponse communication = ensureCourse(
            firstB.idSeccion(), "Comunicacion", "Lectura, escritura y expresion oral."
        );
        CourseResponse science = ensureCourse(
            secondA.idSeccion(), "Ciencia y Tecnologia", "Indagacion cientifica y cuidado del ambiente."
        );

        ensureAssignment(mathTeacher.idDocente(), mathematics.idCurso());
        ensureAssignment(scienceTeacher.idDocente(), communication.idCurso());
        ensureAssignment(scienceTeacher.idDocente(), science.idCurso());

        ensureEnrollment(ana.idAlumno(), firstA.idSeccion());
        ensureEnrollment(luis.idAlumno(), firstB.idSeccion());
        ensureEnrollment(carla.idAlumno(), firstB.idSeccion());
        ensureEnrollment(diego.idAlumno(), secondA.idSeccion());
        ensureEnrollment(valeria.idAlumno(), secondA.idSeccion());

        ensureGrades(mathematics.idCurso(), ana.idAlumno(), "17.00", "15.00", "18.00");
        ensureGrades(communication.idCurso(), luis.idAlumno(), "14.00", "16.00", "15.00");
        ensureGrades(communication.idCurso(), carla.idAlumno(), "18.00", "17.00", "19.00");
        ensureGrades(science.idCurso(), diego.idAlumno(), "13.00", "14.00", "16.00");
        ensureGrades(science.idCurso(), valeria.idAlumno(), "19.00", "18.00", "20.00");
    }

    private UserResponse ensureUser(UserRequest request) {
        return userService.existsByDni(request.dni())
            ? userService.findByDni(request.dni())
            : userService.create(request);
    }

    private SectionResponse ensureSection(String name, String period, int capacity) {
        return sectionService.findAll().stream()
            .filter(section -> section.nombreSeccion().equalsIgnoreCase(name)
                && section.periodoAcademico().equalsIgnoreCase(period))
            .findFirst()
            .orElseGet(() -> sectionService.create(new SectionRequest(name, period, capacity, true)));
    }

    private CourseResponse ensureCourse(Integer sectionId, String name, String description) {
        return courseService.findAll().stream()
            .filter(course -> course.idSeccion().equals(sectionId)
                && course.nombre().equalsIgnoreCase(name))
            .findFirst()
            .orElseGet(() -> courseService.create(new CourseRequest(sectionId, name, description, true)));
    }

    private AssignmentResponse ensureAssignment(Integer teacherId, Integer courseId) {
        return assignmentService.findAll().stream()
            .filter(assignment -> assignment.idDocente().equals(teacherId)
                && assignment.idCurso().equals(courseId))
            .findFirst()
            .orElseGet(() -> assignmentService.create(
                new AssignmentRequest(teacherId, courseId, true)
            ));
    }

    private EnrollmentResponse ensureEnrollment(Integer studentId, Integer sectionId) {
        return enrollmentService.findAll().stream()
            .filter(enrollment -> enrollment.idAlumno().equals(studentId)
                && enrollment.idSeccion().equals(sectionId))
            .findFirst()
            .orElseGet(() -> enrollmentService.create(
                new EnrollmentRequest(studentId, sectionId, true)
            ));
    }

    private void ensureGrade(GradeRequest request) {
        var studentGrades = gradeService.findAll().stream()
            .filter(grade -> grade.idCurso().equals(request.idCurso())
                && grade.idAlumno().equals(request.idAlumno()))
            .toList();
        boolean evaluationExists = studentGrades.stream()
            .anyMatch(grade -> grade.nombreEvaluacion().equalsIgnoreCase(request.nombreEvaluacion()));
        if (!evaluationExists && studentGrades.size() < 3) {
            gradeService.create(request, "12345678", true);
        }
    }

    private void ensureGrades(
        Integer courseId,
        Integer studentId,
        String firstGrade,
        String secondGrade,
        String examGrade
    ) {
        ensureGrade(new GradeRequest(
            courseId, studentId, "Practica calificada 1",
            new BigDecimal(firstGrade), new BigDecimal("33.00")
        ));
        ensureGrade(new GradeRequest(
            courseId, studentId, "Practica calificada 2",
            new BigDecimal(secondGrade), new BigDecimal("33.00")
        ));
        ensureGrade(new GradeRequest(
            courseId, studentId, "Examen parcial",
            new BigDecimal(examGrade), new BigDecimal("34.00")
        ));
    }

    private void createRole(String name, String description) {
        if (roleRepository.findByNombreRol(name).isPresent()) return;
        Rol role = new Rol();
        role.setNombreRol(name);
        role.setDescripcion(description);
        roleRepository.save(role);
    }
}
