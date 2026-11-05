package pl.zpo.muzeum;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Testy całej aplikacji: uruchamiają Springa z tymczasowym PostgreSQL
 * i wysyłają prawdziwe żądania HTTP (przez MockMvc) do kontrolerów.
 * @Transactional -> po każdym teście zmiany w bazie są cofane.
 */
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.models.dir=build/test-uploads"
})
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    // Sala A z danych startowych: id 1, 6 postumentów, zajęte 0 i 1.
    private static final long ROOM_A = 1L;

    @Autowired
    private MockMvc mockMvc;

    /** Testy nigdy nie łączą się ze wspólną bazą z pliku .env – create-drop skasowałoby jej tabele. */
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) throws IOException {
        EmbeddedPostgres postgres = EmbeddedPostgres.start();
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
    }

    @Test
    void returnsSeededRooms() throws Exception {
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Sala A – Rzeźba"))
                .andExpect(jsonPath("$[0].exhibitCount").value(2));
    }

    @Test
    void createsExhibitAndRejectsOccupiedSlot() throws Exception {
        String body = exhibitJson("Nowa rzeźba", 2);

        mockMvc.perform(post("/api/exhibits").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.roomName").value("Sala A – Rzeźba"))
                .andExpect(jsonPath("$.slot").value(2));

        mockMvc.perform(post("/api/exhibits").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/exhibits").param("roomId", String.valueOf(ROOM_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void rejectsSlotOutsideRoom() throws Exception {
        mockMvc.perform(post("/api/exhibits").contentType(MediaType.APPLICATION_JSON)
                        .content(exhibitJson("Za daleko", 6)))
                .andExpect(status().isConflict());
    }

    @Test
    void validationErrorsReturn400WithFields() throws Exception {
        mockMvc.perform(post("/api/exhibits").contentType(MediaType.APPLICATION_JSON)
                        .content(exhibitJson("", 3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void missingSlotReturns400InsteadOfDefaultingToZero() throws Exception {
        // Brak pola "slot" nie może oznaczać postumentu 0.
        String bodyWithoutSlot = """
                { "name": "Bez postumentu", "category": "SCULPTURE", "roomId": %d }
                """.formatted(ROOM_A);

        mockMvc.perform(post("/api/exhibits").contentType(MediaType.APPLICATION_JSON).content(bodyWithoutSlot))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.slot").exists());

        mockMvc.perform(put("/api/exhibits/1").contentType(MediaType.APPLICATION_JSON).content(bodyWithoutSlot))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.slot").exists());
    }

    @Test
    void missingExhibitReturns404() throws Exception {
        mockMvc.perform(get("/api/exhibits/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Eksponat o id 9999 nie istnieje"));
    }

    @Test
    void cannotDeleteRoomWithExhibits() throws Exception {
        mockMvc.perform(delete("/api/rooms/" + ROOM_A))
                .andExpect(status().isConflict());
    }

    @Test
    void uploadsGlbModelAndRejectsOtherFiles() throws Exception {
        MockMultipartFile glb = new MockMultipartFile("file", "kula.glb",
                "model/gltf-binary", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/api/models").file(glb))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(startsWith("/models/")))
                .andExpect(jsonPath("$.originalName").value("kula.glb"));

        MockMultipartFile txt = new MockMultipartFile("file", "notatki.txt",
                "text/plain", "abc".getBytes());
        mockMvc.perform(multipart("/api/models").file(txt))
                .andExpect(status().isBadRequest());
    }

    private static String exhibitJson(String name, int slot) {
        return """
                {
                  "name": "%s",
                  "description": "Test",
                  "category": "SCULPTURE",
                  "year": 2024,
                  "modelUrl": null,
                  "slot": %d,
                  "roomId": %d,
                  "artistId": null
                }
                """.formatted(name, slot, ROOM_A);
    }
}
