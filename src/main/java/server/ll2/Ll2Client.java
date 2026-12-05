package server.ll2;

import server.launch.LaunchSnapshot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Component
public class Ll2Client {

    private final RestClient restClient;

    public Ll2Client(RestClient.Builder builder,
                     @Value("${jigu.ll2.base-url}") String baseUrl) {
        // 빈 값이면 서버는 뜨고 수집만 계속 실패하므로 시작할 때 막는다.
        if (!baseUrl.startsWith("http")) {
            throw new IllegalStateException("LL2 주소가 없습니다. LL2_BASE_URL 또는 LL2DEV_BASE_URL을 설정하세요.");
        }
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public List<LaunchSnapshot> fetchUpcoming(int limit) {
        return fetch("/launches/upcoming/?mode=detailed&limit={limit}", limit);
    }

    public List<LaunchSnapshot> fetchPrevious(int limit) {
        return fetch("/launches/previous/?mode=detailed&limit={limit}", limit);
    }

    private List<LaunchSnapshot> fetch(String path, int limit) {
        Ll2LaunchList body = restClient.get()
                .uri(path, limit)
                .retrieve()
                .body(Ll2LaunchList.class);
        if (body == null || body.results() == null) {
            throw new IllegalStateException("LL2 응답에 results가 없습니다.");
        }
        return body.results().stream()
                .map(Ll2LaunchList.Item::toSnapshot)
                .filter(Objects::nonNull)
                .toList();
    }
}
