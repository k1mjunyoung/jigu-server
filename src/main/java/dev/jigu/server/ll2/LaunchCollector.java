package dev.jigu.server.ll2;

import dev.jigu.server.launch.LaunchSnapshot;
import dev.jigu.server.launch.LaunchSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;
import java.util.function.Supplier;

/**
 * LL2는 시간당 15회까지 호출할 수 있다. 기본 주기는 예정 6회 + 지난 발사 2회다.
 * 실수로 호출하지 않도록 jigu.collector.enabled=true일 때만 동작한다.
 */
@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(name = "jigu.collector.enabled", havingValue = "true")
public class LaunchCollector {

    private final Ll2Client client;
    private final LaunchSyncService syncService;

    @Scheduled(fixedDelayString = "${jigu.collector.upcoming-interval:PT10M}")
    public void collectUpcoming() {
        collect("upcoming", () -> client.fetchUpcoming(50));
    }

    @Scheduled(fixedDelayString = "${jigu.collector.previous-interval:PT30M}")
    public void collectPrevious() {
        collect("previous", () -> client.fetchPrevious(20));
    }

    private void collect(String kind, Supplier<List<LaunchSnapshot>> fetch) {
        try {
            var result = syncService.sync(fetch.get());
            log.info("LL2 {} 수집: 신규 {}, 기존 {}, 일정 변경 {}",
                    kind, result.created(), result.updated(), result.changed());
        } catch (RuntimeException e) {
            // 다음 주기에 다시 시도한다.
            log.error("LL2 {} 수집 실패", kind, e);
        }
    }
}
