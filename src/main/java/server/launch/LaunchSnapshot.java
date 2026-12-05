package server.launch;

import java.time.Instant;

/** 외부에서 읽어 온 발사 한 건의 현재 모습. 필수 값은 파싱 단계에서 보장한다. */
public record LaunchSnapshot(
        String id,
        String name,
        int statusId,
        String statusName,
        Instant net,
        String netPrecision,
        Long providerId,
        String providerName,
        String providerAbbrev,
        String providerCountryCode,
        String rocketName,
        String padName,
        Long locationId,
        String locationName,
        String missionName,
        String missionDescription,
        String missionOrbit,
        String imageUrl,
        String thumbnailUrl,
        boolean webcastLive,
        LaunchDetails details,
        Instant sourceUpdatedAt) {
}
