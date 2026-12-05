package server.launch;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
    private String providerAbbrev;
    private String providerCountryCode;
    private String rocketName;
    private String padName;
    private Long locationId;
    private String locationName;
    private String missionName;

    @Column(columnDefinition = "text")
    private String missionDescription;

    private String missionOrbit;

    @Column(length = 1000)
    private String imageUrl;

    @Column(length = 1000)
    private String thumbnailUrl;

    // 이미 있는 행에 컬럼을 추가할 수 있도록 null을 허용한다.
    private Boolean webcastLive;

    @Convert(converter = LaunchDetailsConverter.class)
    @Column(columnDefinition = "text")
    private LaunchDetails details;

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
        providerAbbrev = s.providerAbbrev();
        providerCountryCode = s.providerCountryCode();
        rocketName = s.rocketName();
        padName = s.padName();
        locationId = s.locationId();
        locationName = s.locationName();
        missionName = s.missionName();
        missionDescription = s.missionDescription();
        missionOrbit = s.missionOrbit();
        imageUrl = s.imageUrl();
        thumbnailUrl = s.thumbnailUrl();
        webcastLive = s.webcastLive();
        details = s.details();
        sourceUpdatedAt = s.sourceUpdatedAt();
        syncedAt = now;
    }
}
