package server.launch;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/** 클라이언트에 주는 형태. details는 상세 응답에만 있다. */
public record LaunchResponse(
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
        Instant updatedAt,
        Instant syncedAt,
        @JsonInclude(JsonInclude.Include.NON_NULL) LaunchDetails details) {

    static LaunchResponse summary(Launch l) {
        return of(l, null);
    }

    static LaunchResponse detail(Launch l) {
        return of(l, l.getDetails() == null ? LaunchDetails.empty() : l.getDetails());
    }

    private static LaunchResponse of(Launch l, LaunchDetails details) {
        return new LaunchResponse(l.getId(), l.getName(), l.getStatusId(), l.getStatusName(), l.getNet(),
                l.getNetPrecision(), l.getProviderId(), l.getProviderName(), l.getProviderAbbrev(),
                l.getProviderCountryCode(), l.getRocketName(), l.getPadName(), l.getLocationId(),
                l.getLocationName(), l.getMissionName(), l.getMissionDescription(), l.getMissionOrbit(),
                l.getImageUrl(), l.getThumbnailUrl(), Boolean.TRUE.equals(l.getWebcastLive()), l.getSourceUpdatedAt(),
                l.getSyncedAt(), details);
    }
}
