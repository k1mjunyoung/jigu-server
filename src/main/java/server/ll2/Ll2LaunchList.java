package server.ll2;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.LoggerFactory;
import server.launch.LaunchDetails;
import server.launch.LaunchSnapshot;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** LL2 목록 응답(mode=detailed) 중 사용하는 필드만 받는다. */
record Ll2LaunchList(List<Item> results) {

    record Item(
            String id,
            String name,
            Named status,
            Instant net,
            @JsonProperty("net_precision") Precision netPrecision,
            @JsonProperty("launch_service_provider") Provider provider,
            Rocket rocket,
            Pad pad,
            Mission mission,
            Image image,
            @JsonProperty("webcast_live") Boolean webcastLive,
            @JsonProperty("vid_urls") List<Url> videos,
            @JsonProperty("info_urls") List<Url> links,
            List<Event> timeline,
            @JsonProperty("last_updated") Instant lastUpdated) {

        /** 식별자, 시각, 상태가 없는 항목은 저장하지 않는다. */
        LaunchSnapshot toSnapshot() {
            if (id == null || name == null || net == null || status == null || status.id() == null) {
                LoggerFactory.getLogger(Ll2LaunchList.class).warn("필수 값이 없는 LL2 항목을 건너뜁니다. id={}", id);
                return null;
            }
            return new LaunchSnapshot(
                    id,
                    name,
                    status.id().intValue(),
                    status.name(),
                    net,
                    netPrecision == null ? null : netPrecision.abbrev(),
                    provider == null ? null : provider.id(),
                    provider == null ? null : provider.name(),
                    provider == null ? null : provider.abbrev(),
                    provider == null ? null : provider.countryCode(),
                    rocket == null || rocket.configuration() == null ? null : rocket.configuration().name(),
                    pad == null ? null : pad.name(),
                    pad == null || pad.location() == null ? null : pad.location().id(),
                    pad == null || pad.location() == null ? null : pad.location().name(),
                    mission == null ? null : mission.name(),
                    mission == null ? null : mission.description(),
                    mission == null || mission.orbit() == null ? null : mission.orbit().name(),
                    image == null ? null : image.url(),
                    image == null ? null : image.thumbnailUrl(),
                    Boolean.TRUE.equals(webcastLive),
                    details(),
                    lastUpdated);
        }

        private LaunchDetails details() {
            return new LaunchDetails(
                    usable(videos)
                            .map(v -> new LaunchDetails.Video(v.url(), v.title(), v.source(), v.publisher(),
                                    Boolean.TRUE.equals(v.live())))
                            .toList(),
                    usable(links)
                            .map(l -> new LaunchDetails.Link(l.url(), l.title(), l.source()))
                            .toList(),
                    stream(timeline)
                            .filter(e -> e.type() != null && e.relativeTime() != null)
                            .map(e -> new LaunchDetails.TimelineEvent(e.type().description(), e.relativeTime()))
                            .toList());
        }

        /** http(s) 주소만 남기고 LL2의 priority가 작은 것부터 놓는다. */
        private static Stream<Url> usable(List<Url> urls) {
            return stream(urls)
                    .filter(u -> u.url() != null && u.url().matches("(?i)https?://.+"))
                    .sorted(Comparator.comparing(Url::priority, Comparator.nullsLast(Comparator.naturalOrder())));
        }

        private static <T> Stream<T> stream(List<T> list) {
            return list == null ? Stream.empty() : list.stream().filter(Objects::nonNull);
        }
    }

    record Named(Long id, String name) {
    }

    record Precision(String abbrev) {
    }

    record Provider(Long id, String name, String abbrev, List<Country> country) {
        String countryCode() {
            return country == null || country.isEmpty() ? null : country.getFirst().code();
        }
    }

    record Country(@JsonProperty("alpha_2_code") String code) {
    }

    record Rocket(Named configuration) {
    }

    record Pad(String name, Named location) {
    }

    record Mission(String name, String description, Named orbit) {
    }

    record Image(@JsonProperty("image_url") String url, @JsonProperty("thumbnail_url") String thumbnailUrl) {
    }

    record Url(Integer priority, String url, String title, String source, String publisher, Boolean live) {
    }

    record Event(EventType type, @JsonProperty("relative_time") String relativeTime) {
    }

    record EventType(String description) {
    }
}
