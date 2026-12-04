package dev.jigu.server.launch;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** 발사 일정의 변경 이력. 이후 알림 발송의 입력이 된다. */
@Entity
@Table(name = "launch_change")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LaunchChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String launchId;

    private Instant oldNet;
    private Instant newNet;
    private String oldNetPrecision;
    private String newNetPrecision;
    private int oldStatusId;
    private int newStatusId;
    private Instant detectedAt;

    static LaunchChange of(Launch before, LaunchSnapshot after, Instant now) {
        LaunchChange change = new LaunchChange();
        change.launchId = before.getId();
        change.oldNet = before.getNet();
        change.newNet = after.net();
        change.oldNetPrecision = before.getNetPrecision();
        change.newNetPrecision = after.netPrecision();
        change.oldStatusId = before.getStatusId();
        change.newStatusId = after.statusId();
        change.detectedAt = now;
        return change;
    }
}
