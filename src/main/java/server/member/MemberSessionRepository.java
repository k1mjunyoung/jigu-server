package server.member;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface MemberSessionRepository extends JpaRepository<MemberSession, String> {

    @EntityGraph(attributePaths = "member")
    Optional<MemberSession> findByTokenHashAndExpiresAtAfter(String tokenHash, Instant now);
}
