package server.launch;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/launches")
@RequiredArgsConstructor
public class LaunchController {

    /** LL2 상태 id. 3 성공, 4 실패, 7 부분 실패. */
    private static final Set<Integer> COMPLETED = Set.of(3, 4, 7);
    private static final int MAX_SIZE = 100;
    /** 결과가 갱신되지 않은 지난 발사가 예정 목록에 남지 않도록, 하루가 지나면 뺀다. */
    private static final Duration UPCOMING_GRACE = Duration.ofDays(1);

    private final LaunchRepository launches;

    public enum Type {
        upcoming, previous
    }

    @GetMapping
    public List<LaunchResponse> list(@RequestParam(defaultValue = "upcoming") Type type,
                                     @RequestParam(defaultValue = "20") int size) {
        if (size < 1 || size > MAX_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size는 1에서 " + MAX_SIZE + " 사이여야 합니다.");
        }
        Limit limit = Limit.of(size);
        List<Launch> found = type == Type.upcoming
                ? launches.findByStatusIdNotInAndNetAfterOrderByNetAsc(
                        COMPLETED, Instant.now().minus(UPCOMING_GRACE), limit)
                : launches.findByStatusIdInOrderByNetDesc(COMPLETED, limit);
        return found.stream().map(LaunchResponse::summary).toList();
    }

    @GetMapping("/{id}")
    public LaunchResponse detail(@PathVariable String id) {
        return launches.findById(id)
                .map(LaunchResponse::detail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
