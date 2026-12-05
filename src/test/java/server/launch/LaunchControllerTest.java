package server.launch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LaunchControllerTest {

    @Autowired MockMvc mvc;
    @Autowired LaunchSyncService service;

    @BeforeEach
    void setUp() {
        service.sync(List.of(
                Snapshots.of("later", 1, "2099-12-20T00:00:00Z"),
                Snapshots.of("sooner", 2, "2099-12-10T00:00:00Z"),
                Snapshots.of("stale", 1, "2020-01-01T00:00:00Z"),
                Snapshots.of("done-old", 3, "2026-11-01T00:00:00Z"),
                Snapshots.of("done-new", 4, "2026-11-30T00:00:00Z")));
    }

    @Test
    void 예정_발사는_가까운_순서() throws Exception {
        mvc.perform(get("/api/launches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("sooner"))
                .andExpect(jsonPath("$[0].net").value("2099-12-10T00:00:00Z"))
                .andExpect(jsonPath("$[0].locationId").value(12))
                .andExpect(jsonPath("$[0].thumbnailUrl").value("https://example.com/t.png"))
                .andExpect(jsonPath("$[0].details").doesNotExist());
    }

    @Test
    void 지난_발사는_최신_순서() throws Exception {
        mvc.perform(get("/api/launches").param("type", "previous").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("done-new"));
    }

    @Test
    void 상세와_오류_응답() throws Exception {
        mvc.perform(get("/api/launches/sooner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.details.videos[0].url").value("https://youtu.be/a"))
                .andExpect(jsonPath("$.details.timeline[0].label").value("Liftoff"));
        mvc.perform(get("/api/launches/none")).andExpect(status().isNotFound());
        mvc.perform(get("/api/launches").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/launches").param("type", "wrong")).andExpect(status().isBadRequest());
    }
}
