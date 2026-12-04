package server.member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** 로그인 한 번. 토큰 원문은 저장하지 않아 DB가 새어도 그대로 쓸 수 없다. */
@Entity
@Table(name = "member_session")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberSession {

    @Id
    @Column(length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false)
    private Instant expiresAt;

    static MemberSession create(String tokenHash, Member member, Instant expiresAt) {
        MemberSession session = new MemberSession();
        session.tokenHash = tokenHash;
        session.member = member;
        session.expiresAt = expiresAt;
        return session;
    }
}
