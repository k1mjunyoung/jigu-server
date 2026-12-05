package server.comment;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import server.launch.LaunchSnapshot;
import server.launch.LaunchSyncService;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CommentFlowTest {

    @Autowired MockMvc mvc;
    @Autowired LaunchSyncService launches;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;

    @BeforeEach
    void setUp() {
        launches.sync(List.of(new LaunchSnapshot("L1", "Falcon 9", 1, "Go", Instant.parse("2099-01-01T00:00:00Z"),
                "MIN", null, null, null, null, null, null, null, null, null, null, null, null, null, false, null, null)));
    }

    @Test
    void 가입한_사용자가_댓글을_쓰고_본인만_지운다() throws Exception {
        String alice = signup("Alice@Example.com", "alice");
        String bob = signup("bob@example.com", "bob");

        String created = send(alice, "/api/launches/L1/comments", "{\"content\":\"  가즈아  \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nickname").value("alice"))
                .andExpect(jsonPath("$.content").value("가즈아"))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        // 로그인하지 않아도 읽을 수 있다.
        mvc.perform(get("/api/launches/L1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("가즈아"))
                .andExpect(jsonPath("$[0].email").doesNotExist());

        mvc.perform(delete("/api/comments/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/comments/" + id).header("Authorization", "Bearer " + bob))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/comments/" + id).header("Authorization", "Bearer " + alice))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/launches/L1/comments")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 댓글_작성의_거절_조건() throws Exception {
        String token = signup("a@example.com", "aaa");

        mvc.perform(post("/api/launches/L1/comments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"x\"}")).andExpect(status().isUnauthorized());
        send("wrong-token", "/api/launches/L1/comments", "{\"content\":\"x\"}").andExpect(status().isUnauthorized());
        send(token, "/api/launches/L1/comments", "{\"content\":\"   \"}").andExpect(status().isBadRequest());
        send(token, "/api/launches/L1/comments", "{\"content\":\"" + "가".repeat(1001) + "\"}")
                .andExpect(status().isBadRequest());
        send(token, "/api/launches/none/comments", "{\"content\":\"x\"}").andExpect(status().isNotFound());
    }

    @Test
    void 로그인과_로그아웃() throws Exception {
        signup("a@example.com", "aaa");

        login("a@example.com", "wrong-password").andExpect(status().isUnauthorized());
        login("none@example.com", "password-1234").andExpect(status().isUnauthorized());
        String body = login(" A@example.com ", "password-1234").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.token");

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.nickname").value("aaa"));
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 중복과_잘못된_입력은_가입할_수_없다() throws Exception {
        signup("a@example.com", "aaa");

        register("a@example.com", "password-1234", "other").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 가입된 이메일입니다."));
        register("b@example.com", "password-1234", "aaa").andExpect(status().isConflict());
        register("not-an-email", "password-1234", "bbb").andExpect(status().isBadRequest());
        register("b@example.com", "short", "bbb").andExpect(status().isBadRequest());
        register("b@example.com", "가".repeat(25), "bbb").andExpect(status().isBadRequest());
        register("b@example.com", "password-1234", "a b").andExpect(status().isBadRequest());
    }

    @Test
    void 비밀번호와_토큰은_원문으로_저장하지_않는다() throws Exception {
        String token = signup("a@example.com", "aaa");
        entityManager.flush();

        assertThat(jdbc.queryForObject("select password_hash from member", String.class))
                .doesNotContain("password-1234");
        assertThat(jdbc.queryForObject("select token_hash from member_session", String.class))
                .isNotEqualTo(token);
    }

    private String signup(String email, String nickname) throws Exception {
        String body = register(email, "password-1234", nickname).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private ResultActions register(String email, String password, String nickname) throws Exception {
        return mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content(
                "{\"email\":\"%s\",\"password\":\"%s\",\"nickname\":\"%s\"}".formatted(email, password, nickname)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }

    private ResultActions send(String token, String path, String json) throws Exception {
        return mvc.perform(post(path).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
