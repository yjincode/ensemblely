package spring.ensemblelyservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import spring.ensemblelyservice.domain.team.TeamAdmin;

import java.util.List;

public interface TeamAdminRepository extends JpaRepository<TeamAdmin, Long> {

    /**
     * 특정 사용자가 특정 팀의 관리자인지 확인
     */
    boolean existsByTeamIdAndUserId(Long teamId, Long userId);

    /**
     * 팀의 관리자 목록 조회
     */
    List<TeamAdmin> findByTeamId(Long teamId);

    /**
     * 팀에서 관리자 제거
     */
    void deleteByTeamIdAndUserId(Long teamId, Long userId);

    /**
     * 팀의 모든 관리자 제거
     */
    void deleteByTeamId(Long teamId);

    /**
     * 팀의 관리자 수 조회
     */
    long countByTeamId(Long teamId);
}
