package dev.jigu.server.ll2;

import dev.jigu.server.launch.LaunchSnapshot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Component
public class Ll2Client {

    private final RestClient restClient;

    public Ll2Client(RestClient.Builder builder,
                     @Value("${jigu.ll2.base-url:https://lldev.thespacedevs.com/2.3.0}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public List<LaunchSnapshot> fetchUpcoming(int limit) {
        return fetch("/launches/upcoming/?limit={limit}", limit);
    }

    public List<LaunchSnapshot> fetchPrevious(int limit) {
        return fetch("/launches/previous/?limit={limit}", limit);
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
