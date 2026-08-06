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

        int secondGradeId = createGrade(token, courseId, studentId, "Practica calificada 2", "15.00");
        int thirdGradeId = createGrade(token, courseId, studentId, "Examen parcial", "18.00");

        mockMvc.perform(put("/api/notas/{id}", initialGradeId)
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(courseId, studentId, "Practica calificada 1 actualizada", "16.00")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.calificacion").value(16.0));

        mockMvc.perform(post("/api/notas")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(courseId, studentId, "Evaluacion excedente", "20.00")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Solo se permiten 3 notas por alumno y curso."));

        mockMvc.perform(delete("/api/notas/{id}", secondGradeId)
                .header("Authorization", bearer(token)))
            .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/notas/{id}", thirdGradeId)
                .header("Authorization", bearer(token)))
            .andExpect(status().isNoContent());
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

    private int createGrade(
        String token,
        int courseId,
        int studentId,
        String evaluation,
        String grade
    ) throws Exception {
        String body = mockMvc.perform(post("/api/notas")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(gradeJson(courseId, studentId, evaluation, grade)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id_nota").asInt();
    }

    private String gradeJson(int courseId, int studentId, String evaluation, String grade) {
        return """
            {
              "id_curso": %d,
              "id_alumno": %d,
              "nombre_evaluacion": "%s",
              "calificacion": %s,
              "ponderacion": 30.00
            }
            """.formatted(courseId, studentId, evaluation, grade);
    }
}
