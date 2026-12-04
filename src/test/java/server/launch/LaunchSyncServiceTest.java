package server.launch;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class LaunchSyncServiceTest {

    @Autowired LaunchSyncService service;
    @Autowired LaunchRepository launches;
    @Autowired LaunchChangeRepository changes;
    @Autowired EntityManager entityManager;

    @Test
    void 상세_값을_저장하고_다시_읽는다() {
        service.sync(List.of(Snapshots.of("a", 1, "2026-12-10T00:00:00Z")));
        entityManager.flush();
        entityManager.clear();

        assertThat(launches.findById("a").orElseThrow().getDetails()).isEqualTo(Snapshots.details());
    }

    @Test
    void 같은_데이터를_다시_수집해도_이력이_쌓이지_않는다() {
        var snapshot = Snapshots.of("a", 1, "2026-12-10T00:00:00Z");

        assertThat(service.sync(List.of(snapshot)).created()).isEqualTo(1);
        var again = service.sync(List.of(snapshot));

        assertThat(again.created()).isZero();
        assertThat(again.changed()).isZero();
        assertThat(launches.count()).isEqualTo(1);
        assertThat(changes.count()).isZero();
    }

    @Test
    void 예정_시각이_바뀌면_이전값과_새값을_남긴다() {
        service.sync(List.of(Snapshots.of("a", 1, "2026-12-10T00:00:00Z")));

        var result = service.sync(List.of(Snapshots.of("a", 1, "2026-12-11T03:00:00Z")));

        assertThat(result.changed()).isEqualTo(1);
        assertThat(changes.findByLaunchIdOrderByIdAsc("a")).singleElement().satisfies(c -> {
            assertThat(c.getOldNet()).isEqualTo(Instant.parse("2026-12-10T00:00:00Z"));
            assertThat(c.getNewNet()).isEqualTo(Instant.parse("2026-12-11T03:00:00Z"));
        });
        assertThat(launches.findById("a").orElseThrow().getNet()).isEqualTo(Instant.parse("2026-12-11T03:00:00Z"));
    }

    @Test
    void 상태만_바뀌어도_이력을_남긴다() {
        service.sync(List.of(Snapshots.of("a", 1, "2026-12-10T00:00:00Z")));

        assertThat(service.sync(List.of(Snapshots.of("a", 3, "2026-12-10T00:00:00Z"))).changed()).isEqualTo(1);
    }
}
