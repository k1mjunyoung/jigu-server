package dev.jigu.server.ll2;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jigu.server.launch.LaunchSnapshot;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

/** LL2 목록 응답 중 사용하는 필드만 받는다. */
record Ll2LaunchList(List<Item> results) {

    record Item(
            String id,
            String name,
            Named status,
            Instant net,
            @JsonProperty("net_precision") Precision netPrecision,
            @JsonProperty("launch_service_provider") Named provider,
            Rocket rocket,
            Pad pad,
            Mission mission,
            Image image,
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
                    rocket == null || rocket.configuration() == null ? null : rocket.configuration().name(),
                    pad == null ? null : pad.name(),
                    pad == null || pad.location() == null ? null : pad.location().name(),
                    mission == null ? null : mission.name(),
                    mission == null ? null : mission.description(),
                    image == null ? null : image.url(),
                    lastUpdated);
        }
    }

    record Named(Long id, String name) {
    }

    record Precision(String abbrev) {
    }

    record Rocket(Named configuration) {
    }

    record Pad(String name, Named location) {
    }

    record Mission(String name, String description) {
    }

    record Image(@JsonProperty("image_url") String url) {
    }
}
