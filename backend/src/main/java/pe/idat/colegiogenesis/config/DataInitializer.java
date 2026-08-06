package pe.idat.colegiogenesis.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import pe.idat.colegiogenesis.dto.AssignmentRequest;
import pe.idat.colegiogenesis.dto.CourseRequest;
import pe.idat.colegiogenesis.dto.EnrollmentRequest;
import pe.idat.colegiogenesis.dto.GradeRequest;
import pe.idat.colegiogenesis.dto.SectionRequest;
import pe.idat.colegiogenesis.dto.UserRequest;
import pe.idat.colegiogenesis.model.Rol;
import pe.idat.colegiogenesis.repository.RolRepository;
import pe.idat.colegiogenesis.repository.UsuarioRepository;
import pe.idat.colegiogenesis.service.AssignmentService;
import pe.idat.colegiogenesis.service.CourseService;
import pe.idat.colegiogenesis.service.EnrollmentService;
import pe.idat.colegiogenesis.service.GradeService;
import pe.idat.colegiogenesis.service.PeopleService;
import pe.idat.colegiogenesis.service.SectionService;
import pe.idat.colegiogenesis.service.UserService;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository roleRepository;
    private final UsuarioRepository userRepository;
    private final UserService userService;
    private final SectionService sectionService;
    private final CourseService courseService;
    private final PeopleService peopleService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final GradeService gradeService;

    public DataInitializer(
        RolRepository roleRepository,
        UsuarioRepository userRepository,
        UserService userService,
        SectionService sectionService,
        CourseService courseService,
        PeopleService peopleService,
        AssignmentService assignmentService,
        EnrollmentService enrollmentService,
        GradeService gradeService
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.sectionService = sectionService;
        this.courseService = courseService;
        this.peopleService = peopleService;
        this.assignmentService = assignmentService;
        this.enrollmentService = enrollmentService;
        this.gradeService = gradeService;
    }

    @Override
    public void run(String... args) {
        createRole("ADMIN", "Gestion completa del sistema");
        createRole("PROFESOR", "Consulta de cursos y registro de notas");
        createRole("ESTUDIANTE", "Consulta de matricula y calificaciones");

        if (userRepository.count() > 0) return;

        userService.create(new UserRequest(
            "12345678", "Maria", "Torres", "maria.torres@genesis.edu.pe", "Admin123",
            "ADMIN", true, null, null, null, null, null
        ));
        userService.create(new UserRequest(
            "68125470", "Jorge", "Ramirez", "jorge.ramirez@genesis.edu.pe", "Docente1",
            "PROFESOR", true, "Matematica", "Licenciado en Educacion", "987654321", null, null
        ));
        userService.create(new UserRequest(
            "75190346", "Ana", "Paredes", "ana.paredes@genesis.edu.pe", "Alumno1",
            "ESTUDIANTE", true, null, null, "965432187", "45879612", LocalDate.of(2012, 3, 18)
        ));

        var section = sectionService.create(new SectionRequest("1ro A", "2026-II", 30, true));
        var course = courseService.create(new CourseRequest(
            section.idSeccion(), "Matematica", "Razonamiento, algebra y resolucion de problemas.", true
        ));
        var teacher = peopleService.teachers().get(0);
        var student = peopleService.students().get(0);
        assignmentService.create(new AssignmentRequest(teacher.idDocente(), course.idCurso(), true));
        enrollmentService.create(new EnrollmentRequest(
            student.idAlumno(), section.idSeccion(), LocalDate.now(), true
        ));
        gradeService.create(new GradeRequest(
            course.idCurso(), student.idAlumno(), "Practica calificada 1",
            new BigDecimal("17.00"), new BigDecimal("20.00")
        ), "12345678", true);
    }

    private void createRole(String name, String description) {
        if (roleRepository.findByNombreRol(name).isPresent()) return;
        Rol role = new Rol();
        role.setNombreRol(name);
        role.setDescripcion(description);
        roleRepository.save(role);
    }
}
