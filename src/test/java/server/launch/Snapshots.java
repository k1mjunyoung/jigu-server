package server.launch;

import java.time.Instant;
import java.util.List;

final class Snapshots {

    static LaunchSnapshot of(String id, int statusId, String net) {
        return new LaunchSnapshot(id, "Falcon 9 | " + id, statusId, "status " + statusId, Instant.parse(net),
                "MIN", 121L, "SpaceX", "SpX", "US", "Falcon 9", "SLC-40", 12L, "Cape", null, null, null, null,
                "https://example.com/t.png", false, details(), Instant.parse("2026-12-01T00:00:00Z"));
    }

    static LaunchDetails details() {
        return new LaunchDetails(
                List.of(new LaunchDetails.Video("https://youtu.be/a", "중계", "youtube.com", "SpaceX", true)),
                List.of(new LaunchDetails.Link("https://example.com", "정보", "example.com")),
                List.of(new LaunchDetails.TimelineEvent("Liftoff", "PT0S")));
    }
}
