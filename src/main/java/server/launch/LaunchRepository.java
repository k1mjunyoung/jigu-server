package server.launch;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface LaunchRepository extends JpaRepository<Launch, String> {

    List<Launch> findByStatusIdNotInAndNetAfterOrderByNetAsc(Collection<Integer> statusIds, Instant after, Limit limit);

    List<Launch> findByStatusIdInOrderByNetDesc(Collection<Integer> statusIds, Limit limit);
}
