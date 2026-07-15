package com.duoc.cursos.api;

import com.duoc.cursos.dto.CursoRequest;
import com.duoc.cursos.dto.InscripcionRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CursosFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String estudianteToken;
    private String instructorToken;

    @BeforeEach
    void login() throws Exception {
        estudianteToken = obtainToken("estudiante", "est123");
        instructorToken = obtainToken("instructor", "inst123");
    }

    @Test
    void flujoCompletoCursosInscripcionStorageYBff() throws Exception {
        mockMvc.perform(get("/api/cursos")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").exists());

        CursoRequest nuevo = new CursoRequest();
        nuevo.setNombre("Kafka Avanzado");
        nuevo.setInstructor("Test");
        nuevo.setDuracionHoras(15);
        nuevo.setCosto(new BigDecimal("50000"));
        nuevo.setDescripcion("Streams");

        mockMvc.perform(post("/api/cursos")
                        .header("Authorization", "Bearer " + instructorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());

        MvcResult cursosResult = mockMvc.perform(get("/api/cursos")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode cursos = objectMapper.readTree(cursosResult.getResponse().getContentAsString());
        long cursoId = cursos.get(0).get("id").asLong();

        InscripcionRequest inscReq = new InscripcionRequest();
        inscReq.setNombreEstudiante("Pedro Estudiante");
        inscReq.setEmailEstudiante("pedro@duoc.cl");
        inscReq.setCursoIds(List.of(cursoId));

        MvcResult inscResult = mockMvc.perform(post("/api/inscripciones")
                        .header("Authorization", "Bearer " + estudianteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroResumen").exists())
                .andExpect(jsonPath("$.totalPagar").exists())
                .andReturn();

        long numeroResumen = objectMapper.readTree(inscResult.getResponse().getContentAsString())
                .get("numeroResumen").asLong();

        mockMvc.perform(get("/api/inscripciones/" + numeroResumen + "/archivo-local")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/resumenes/" + numeroResumen + "/upload")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storage").value("LOCAL"));

        mockMvc.perform(get("/api/resumenes/" + numeroResumen + "/download")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/resumenes/" + numeroResumen)
                        .header("Authorization", "Bearer " + estudianteToken)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Resumen corregido"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bff/colas/producir/" + numeroResumen)
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accion").value("PRODUCIR"));

        // Sin RabbitMQ el SyncInscripcionPublisher ya persistio resumen_compra al crear.
        mockMvc.perform(get("/api/resumen-compra/" + numeroResumen)
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PROCESADO"));

        mockMvc.perform(get("/api/examenes")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/calificaciones")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/bff/colas/estado")
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResumenesProcesados").isNumber());

        mockMvc.perform(delete("/api/resumenes/" + numeroResumen)
                        .header("Authorization", "Bearer " + estudianteToken))
                .andExpect(status().isOk());
    }

    @Test
    void estudianteNoPuedeCrearCurso() throws Exception {
        CursoRequest nuevo = new CursoRequest();
        nuevo.setNombre("No permitido");
        nuevo.setInstructor("X");
        nuevo.setDuracionHoras(1);
        nuevo.setCosto(BigDecimal.ONE);

        mockMvc.perform(post("/api/cursos")
                        .header("Authorization", "Bearer " + estudianteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginInvalido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "estudiante",
                                "password", "mala"
                        ))))
                .andExpect(status().isUnauthorized());
    }

    private String obtainToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
        assertThat(token).isNotBlank();
        return token;
    }
}
