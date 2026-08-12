package pe.idat.colegiogenesis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import pe.idat.colegiogenesis.config.DataInitializer;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    private static final List<String> TABLES = List.of(
        "rol",
        "usuario",
        "docente",
        "alumno",
        "seccion",
        "curso",
        "asignacion_curso",
        "matricula",
        "nota_curso"
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private DataInitializer dataInitializer;

    @Test
    void h2SchemaAndDemoDataAreOperational() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
        }
        TABLES.forEach(table -> {
            Integer count = jdbcTemplate.queryForObject("select count(*) from " + table, Integer.class);
            assertTrue(count != null && count > 0, "La tabla " + table + " debe contener datos de prueba");
        });
    }

    @Test
    void demoDataIncludesTheExpandedAcademicCatalog() {
        assertEquals(8, jdbcTemplate.queryForObject("select count(*) from usuario", Integer.class));
        assertEquals(2, jdbcTemplate.queryForObject(
            "select count(*) from usuario u join rol r on r.id_rol = u.id_rol where r.nombre_rol = 'PROFESOR'",
            Integer.class
        ));
        assertEquals(5, jdbcTemplate.queryForObject(
            "select count(*) from usuario u join rol r on r.id_rol = u.id_rol where r.nombre_rol = 'ESTUDIANTE'",
            Integer.class
        ));
        assertEquals(3, jdbcTemplate.queryForObject("select count(*) from seccion", Integer.class));
        assertEquals(3, jdbcTemplate.queryForObject("select count(*) from curso", Integer.class));
        assertEquals(3, jdbcTemplate.queryForObject("select count(*) from asignacion_curso", Integer.class));
        assertEquals(5, jdbcTemplate.queryForObject("select count(*) from matricula", Integer.class));
        assertEquals(15, jdbcTemplate.queryForObject("select count(*) from nota_curso", Integer.class));
        assertEquals(5, jdbcTemplate.queryForObject(
            "select count(*) from (select id_alumno, id_curso from nota_curso group by id_alumno, id_curso having count(*) = 3) grades",
            Integer.class
        ));
        assertEquals(5, jdbcTemplate.queryForObject(
            "select count(*) from (select id_alumno, id_curso from nota_curso group by id_alumno, id_curso having sum(ponderacion) = 100) weighted_grades",
            Integer.class
        ));
    }

    @Test
    void demoDataInitializerDoesNotDuplicateRecords() {
        List<Integer> countsBefore = TABLES.stream()
            .map(table -> jdbcTemplate.queryForObject("select count(*) from " + table, Integer.class))
            .toList();

        dataInitializer.run();

        List<Integer> countsAfter = TABLES.stream()
            .map(table -> jdbcTemplate.queryForObject("select count(*) from " + table, Integer.class))
            .toList();
        assertEquals(countsBefore, countsAfter);
    }

    @Test
    void adminCanCompleteSectionAndCourseCrud() throws Exception {
        String token = login("12345678", "Admin123");

        String sectionBody = mockMvc.perform(post("/api/secciones")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "nombre_seccion": "Temporal QA",
                      "periodo_academico": "2099-I",
                      "capacidad_maxima": 20,
                      "estado": true
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern("/api/secciones/\\d+")))
            .andReturn().getResponse().getContentAsString();
        int sectionId = objectMapper.readTree(sectionBody).get("id_seccion").asInt();

        String courseBody = mockMvc.perform(post("/api/cursos")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id_seccion": %d,
                      "nombre": "Curso temporal",
                      "descripcion": "Creado por la prueba de integracion",
                      "estado": true
                    }
                    """.formatted(sectionId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Curso temporal"))
            .andReturn().getResponse().getContentAsString();
        int courseId = objectMapper.readTree(courseBody).get("id_curso").asInt();

        mockMvc.perform(get("/api/cursos/{id}", courseId)
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id_seccion").value(sectionId));

        mockMvc.perform(put("/api/cursos/{id}", courseId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id_seccion": %d,
                      "nombre": "Curso temporal actualizado",
                      "descripcion": "Actualizado por la prueba de integracion",
                      "estado": true
                    }
                    """.formatted(sectionId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Curso temporal actualizado"));

        mockMvc.perform(delete("/api/cursos/{id}", courseId)
                .header("Authorization", bearer(token)))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/secciones/{id}", sectionId)
                .header("Authorization", bearer(token)))
            .andExpect(status().isNoContent());
    }

    @Test
    void validationAndRoleRulesReturnConsistentErrors() throws Exception {
        String adminToken = login("12345678", "Admin123");
        String studentToken = login("75190346", "Alumno1");

        mockMvc.perform(post("/api/secciones")
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "nombre_seccion": "Sin capacidad",
                      "periodo_academico": "2026-II"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Revisa los datos enviados."))
            .andExpect(jsonPath("$.errors.capacidadMaxima").exists());

        mockMvc.perform(get("/api/usuarios")
                .header("Authorization", bearer(studentToken)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void userAvailabilityAndThreeGradeLimitFollowTheFormRules() throws Exception {
        String token = login("12345678", "Admin123");

        mockMvc.perform(get("/api/usuarios/check-dni/{dni}", "12345678")
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(true));
        mockMvc.perform(get("/api/usuarios/check-email/{email}", "maria.torres@genesis.edu.pe")
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(true));

        String gradesBody = mockMvc.perform(get("/api/notas")
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode initialGrade = objectMapper.readTree(gradesBody).get(0);
        int initialGradeId = initialGrade.get("id_nota").asInt();
        int courseId = initialGrade.get("id_curso").asInt();
        int studentId = initialGrade.get("id_alumno").asInt();

        mockMvc.perform(put("/api/notas/{id}", initialGradeId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(
                    courseId,
                    studentId,
                    initialGrade.get("nombre_evaluacion").asText(),
                    "16.00",
                    initialGrade.get("ponderacion").asText()
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.calificacion").value(16.0));

        mockMvc.perform(post("/api/notas")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(courseId, studentId, "Evaluacion excedente", "20.00", "33.00")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Solo se permiten 3 notas por alumno y curso."));

        mockMvc.perform(put("/api/notas/{id}", initialGradeId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(
                    courseId,
                    studentId,
                    initialGrade.get("nombre_evaluacion").asText(),
                    initialGrade.get("calificacion").asText(),
                    initialGrade.get("ponderacion").asText()
                )))
            .andExpect(status().isOk());
    }

    @Test
    void teacherOnlyListsAssignedCoursesAndTheirActiveEnrollments() throws Exception {
        String adminToken = login("12345678", "Admin123");
        String teacherToken = login("68125470", "Docente1");

        String sectionBody = mockMvc.perform(post("/api/secciones")
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "nombre_seccion": "Sin asignacion docente",
                      "periodo_academico": "2099-II",
                      "capacidad_maxima": 20,
                      "estado": true
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        int sectionId = objectMapper.readTree(sectionBody).get("id_seccion").asInt();

        String courseBody = mockMvc.perform(post("/api/cursos")
                .header("Authorization", bearer(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id_seccion": %d,
                      "nombre": "Curso no asignado",
                      "descripcion": "No debe aparecer para el docente",
                      "estado": true
                    }
                    """.formatted(sectionId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        int unassignedCourseId = objectMapper.readTree(courseBody).get("id_curso").asInt();

        String teacherCoursesBody = mockMvc.perform(get("/api/cursos")
                .header("Authorization", bearer(teacherToken)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode teacherCourses = objectMapper.readTree(teacherCoursesBody);
        assertTrue(teacherCourses.isArray() && teacherCourses.size() > 0);
        assertTrue(teacherCourses.findValues("id_curso").stream()
            .noneMatch(id -> id.asInt() == unassignedCourseId));

        mockMvc.perform(get("/api/matriculas")
                .header("Authorization", bearer(teacherToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].estado").value(true));

        mockMvc.perform(delete("/api/cursos/{id}", unassignedCourseId)
                .header("Authorization", bearer(adminToken)))
            .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/secciones/{id}", sectionId)
                .header("Authorization", bearer(adminToken)))
            .andExpect(status().isNoContent());
    }

    @Test
    void enrollmentDateIsImmutableAndGradeWeightDefaultsToThirtyThree() throws Exception {
        String token = login("12345678", "Admin123");

        String enrollmentsBody = mockMvc.perform(get("/api/matriculas")
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode enrollment = objectMapper.readTree(enrollmentsBody).get(0);
        int enrollmentId = enrollment.get("id_matricula").asInt();
        String originalDate = enrollment.get("fecha_matricula").asText();

        mockMvc.perform(put("/api/matriculas/{id}", enrollmentId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id_alumno": %d,
                      "id_seccion": %d,
                      "fecha_matricula": "1999-01-01",
                      "estado": true
                    }
                    """.formatted(
                        enrollment.get("id_alumno").asInt(),
                        enrollment.get("id_seccion").asInt()
                    )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.fecha_matricula").value(originalDate));

        String gradesBody = mockMvc.perform(get("/api/notas")
                .header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode grade = null;
        for (JsonNode item : objectMapper.readTree(gradesBody)) {
            if (item.get("ponderacion").asDouble() == 33.0) {
                grade = item;
                break;
            }
        }
        if (grade == null) throw new IllegalStateException("No encontramos una nota con peso 33%.");

        mockMvc.perform(delete("/api/notas/{id}", grade.get("id_nota").asInt())
                .header("Authorization", bearer(token)))
            .andExpect(status().isNoContent());

        String createdBody = mockMvc.perform(post("/api/notas")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id_curso": %d,
                      "id_alumno": %d,
                      "nombre_evaluacion": "%s",
                      "calificacion": %s
                    }
                    """.formatted(
                        grade.get("id_curso").asInt(),
                        grade.get("id_alumno").asInt(),
                        grade.get("nombre_evaluacion").asText(),
                        grade.get("calificacion").asText()
                    )))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.ponderacion").value(33.0))
            .andReturn().getResponse().getContentAsString();
        assertTrue(objectMapper.readTree(createdBody).get("id_nota").asInt() > 0);
    }

    @Test
    void swaggerDefinitionAndInterfaceArePublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Colegio Genesis API"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().isOk());
    }

    private String login(String dni, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"dni":"%s","password":"%s"}
                    """.formatted(dni, password)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode response = objectMapper.readTree(body);
        return response.get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String gradeJson(
        int courseId,
        int studentId,
        String evaluation,
        String grade,
        String weight
    ) {
        return """
            {
              "id_curso": %d,
              "id_alumno": %d,
              "nombre_evaluacion": "%s",
              "calificacion": %s,
              "ponderacion": %s
            }
            """.formatted(courseId, studentId, evaluation, grade, weight);
    }
}
