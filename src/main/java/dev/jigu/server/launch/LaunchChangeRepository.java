package dev.jigu.server.launch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LaunchChangeRepository extends JpaRepository<LaunchChange, Long> {

    List<LaunchChange> findByLaunchIdOrderByIdAsc(String launchId);
}
