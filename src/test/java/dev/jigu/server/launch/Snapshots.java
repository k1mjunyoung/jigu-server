package dev.jigu.server.launch;

import java.time.Instant;

final class Snapshots {

    static LaunchSnapshot of(String id, int statusId, String net) {
        return new LaunchSnapshot(id, "Falcon 9 | " + id, statusId, "status " + statusId, Instant.parse(net),
                "MIN", 121L, "SpaceX", "Falcon 9", "SLC-40", "Cape", null, null, null,
                Instant.parse("2026-12-01T00:00:00Z"));
    }
}
