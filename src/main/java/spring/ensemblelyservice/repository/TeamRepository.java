package spring.ensemblelyservice.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import spring.ensemblelyservice.domain.team.EntityStatus;
import spring.ensemblelyservice.domain.team.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {

    boolean existsByTeamLeaderIdAndNameAndStatus(Long teamLeaderId, String name, EntityStatus status);

    /**
     * 사용자가 속한 팀 목록 조회 (리더이거나 멤버인 경우)
     */
    @Query("SELECT DISTINCT t FROM Team t " +
           "LEFT JOIN TeamMember tm ON t.id = tm.teamId " +
           "WHERE t.status = 'ACTIVE' " +
           "AND (t.teamLeaderId = :userId OR tm.userId = :userId)")
    List<Team> findTeamsByUserId(@Param("userId") Long userId);
}
