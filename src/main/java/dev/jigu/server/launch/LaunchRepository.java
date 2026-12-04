package dev.jigu.server.launch;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LaunchRepository extends JpaRepository<Launch, String> {

    List<Launch> findByStatusIdNotInOrderByNetAsc(Collection<Integer> statusIds, Limit limit);

    List<Launch> findByStatusIdInOrderByNetDesc(Collection<Integer> statusIds, Limit limit);
}
