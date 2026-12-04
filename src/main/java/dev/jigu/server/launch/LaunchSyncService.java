package dev.jigu.server.launch;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LaunchSyncService {

    private final LaunchRepository launches;
    private final LaunchChangeRepository changes;

    public record Result(int created, int updated, int changed) {
    }

    /** 같은 입력을 다시 넣어도 결과가 같다. 변경 이력은 값이 달라졌을 때만 쌓인다. */
    @Transactional
    public Result sync(List<LaunchSnapshot> snapshots) {
        Instant now = Instant.now();
        Map<String, LaunchSnapshot> incoming = snapshots.stream()
                .collect(Collectors.toMap(LaunchSnapshot::id, Function.identity(), (a, b) -> b));
        Map<String, Launch> existing = launches.findAllById(incoming.keySet()).stream()
                .collect(Collectors.toMap(Launch::getId, Function.identity()));

        int created = 0;
        int changed = 0;
        for (LaunchSnapshot snapshot : incoming.values()) {
            Launch launch = existing.get(snapshot.id());
            if (launch == null) {
                launches.save(Launch.create(snapshot, now));
                created++;
                continue;
            }
            var change = launch.update(snapshot, now);
            if (change.isPresent()) {
                changes.save(change.get());
                changed++;
            }
        }
        return new Result(created, existing.size(), changed);
    }
}
