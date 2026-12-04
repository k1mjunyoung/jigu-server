package dev.jigu.server.launch;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "launch")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Launch {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private String name;

    private int statusId;
    private String statusName;

    @Column(nullable = false)
    private Instant net;

    private String netPrecision;
    private Long providerId;
    private String providerName;
    private String rocketName;
    private String padName;
    private String locationName;
    private String missionName;

    @Column(columnDefinition = "text")
    private String missionDescription;

    @Column(length = 1000)
    private String imageUrl;

    private Instant sourceUpdatedAt;
    private Instant syncedAt;

    public static Launch create(LaunchSnapshot snapshot, Instant now) {
        Launch launch = new Launch();
        launch.id = snapshot.id();
        launch.copy(snapshot, now);
        return launch;
    }

    /** 최신 값으로 덮어쓰고, 알림 대상이 되는 변화(시각, 정밀도, 상태)가 있으면 돌려준다. */
    public Optional<LaunchChange> update(LaunchSnapshot snapshot, Instant now) {
        boolean changed = !net.equals(snapshot.net())
                || !Objects.equals(netPrecision, snapshot.netPrecision())
                || statusId != snapshot.statusId();
        Optional<LaunchChange> change = changed
                ? Optional.of(LaunchChange.of(this, snapshot, now))
                : Optional.empty();
        copy(snapshot, now);
        return change;
    }

    private void copy(LaunchSnapshot s, Instant now) {
        name = s.name();
        statusId = s.statusId();
        statusName = s.statusName();
        net = s.net();
        netPrecision = s.netPrecision();
        providerId = s.providerId();
        providerName = s.providerName();
        rocketName = s.rocketName();
        padName = s.padName();
        locationName = s.locationName();
        missionName = s.missionName();
        missionDescription = s.missionDescription();
        imageUrl = s.imageUrl();
        sourceUpdatedAt = s.sourceUpdatedAt();
        syncedAt = now;
    }
}
