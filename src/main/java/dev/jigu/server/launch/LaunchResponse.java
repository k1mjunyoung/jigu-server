package dev.jigu.server.launch;

import java.time.Instant;

public record LaunchResponse(
        String id,
        String name,
        int statusId,
        String statusName,
        Instant net,
        String netPrecision,
        Long providerId,
        String providerName,
        String rocketName,
        String padName,
        String locationName,
        String missionName,
        String missionDescription,
        String imageUrl,
        Instant syncedAt) {

    static LaunchResponse from(Launch l) {
        return new LaunchResponse(l.getId(), l.getName(), l.getStatusId(), l.getStatusName(), l.getNet(),
                l.getNetPrecision(), l.getProviderId(), l.getProviderName(), l.getRocketName(), l.getPadName(),
                l.getLocationName(), l.getMissionName(), l.getMissionDescription(), l.getImageUrl(),
                l.getSyncedAt());
    }
}
