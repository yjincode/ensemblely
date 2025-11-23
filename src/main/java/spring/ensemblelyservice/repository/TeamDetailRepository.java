package spring.ensemblelyservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.ensemblelyservice.domain.team.TeamDetail;

public interface TeamDetailRepository extends JpaRepository<TeamDetail, Long> {

    Optional<TeamDetail> findByTeamId(Long teamId);
}
