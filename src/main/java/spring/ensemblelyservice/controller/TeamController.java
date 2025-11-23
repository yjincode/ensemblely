package spring.ensemblelyservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import spring.ensemblelyservice.config.auth.CurrentUserId;
import spring.ensemblelyservice.dto.team.TeamDto;
import spring.ensemblelyservice.dto.team.TeamDetailDto;
import spring.ensemblelyservice.service.team.TeamDetailService;
import spring.ensemblelyservice.service.team.TeamService;

import java.util.List;

/**
 * 팀 관련 API 컨트롤러
 */
@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
@Slf4j
public class TeamController {

    private final TeamService teamService;
    private final TeamDetailService teamDetailService;

    /**
     * 팀 생성
     * POST /api/v1/teams
     */
    @PostMapping
    public ResponseEntity<TeamDto.CreateTeamResponse> createTeam(
            @CurrentUserId Long userId,
            @RequestBody TeamDto.CreateRequest request) {

        log.info("팀 생성 API 호출 - userId: {}", userId);

        TeamDto.CreateTeamResponse response = teamService.createTeam(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 팀 가입 신청
     * POST /api/v1/teams/{teamId}/join
     */
    @PostMapping("/{teamId}/join")
    public ResponseEntity<TeamDto.JoinTeamResponse> joinTeam(
            @PathVariable Long teamId,
            @CurrentUserId Long userId) {

        log.info("팀 가입 API 호출 - userId: {}, teamId: {}", userId, teamId);

        TeamDto.JoinTeamResponse response = teamService.joinTeam(userId, teamId);
        return ResponseEntity.ok(response);
    }

    /**
     * 팀 멤버 목록 조회
     * GET /api/v1/teams/{teamId}/members
     */
    @GetMapping("/{teamId}/members")
    public ResponseEntity<List<Long>> getTeamMembers(
            @PathVariable Long teamId) {

        log.info("팀 멤버 목록 조회 API 호출 - teamId: {}", teamId);

        List<Long> memberIds = teamService.getTeamMembers(teamId);
        return ResponseEntity.ok(memberIds);
    }

    /**
     * 관리자 추가 (리더만 가능)
     * POST /api/v1/teams/{teamId}/admins/{targetUserId}
     */
    @PostMapping("/{teamId}/admins/{targetUserId}")
    public ResponseEntity<Void> addAdmin(
            @PathVariable Long teamId,
            @PathVariable Long targetUserId,
            @CurrentUserId Long userId) {

        log.info("관리자 추가 API 호출 - requesterId: {}, teamId: {}, targetUserId: {}",
                userId, teamId, targetUserId);

        teamService.addAdmin(userId, teamId, targetUserId);
        return ResponseEntity.ok().build();
    }

    /**
     * 관리자 제거 (리더만 가능)
     * DELETE /api/v1/teams/{teamId}/admins/{targetUserId}
     */
    @DeleteMapping("/{teamId}/admins/{targetUserId}")
    public ResponseEntity<Void> removeAdmin(
            @PathVariable Long teamId,
            @PathVariable Long targetUserId,
            @CurrentUserId Long userId) {

        log.info("관리자 제거 API 호출 - requesterId: {}, teamId: {}, targetUserId: {}",
                userId, teamId, targetUserId);

        teamService.removeAdmin(userId, teamId, targetUserId);
        return ResponseEntity.ok().build();
    }

    /**
     * 사용자의 팀 목록 조회
     * GET /api/v1/teams/my
     */
    @GetMapping("/my")
    public ResponseEntity<TeamDto.GetTeamsResponse> getMyTeams(
            @CurrentUserId Long userId) {

        log.info("내 팀 목록 조회 API 호출 - userId: {}", userId);

        TeamDto.GetTeamsResponse response = teamService.getUserTeams(userId);
        return ResponseEntity.ok(response);
    }

    // === TeamDetail ===

    /**
     * 팀 상세 조회
     * GET /api/v1/teams/{teamId}
     */
    @GetMapping("/{teamId}")
    public ResponseEntity<TeamDetailDto.Response> getTeamDetail(
            @PathVariable Long teamId,
            @CurrentUserId Long userId) {

        TeamDetailDto.Response response = teamDetailService.getTeamDetail(teamId, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * 팀 프로필 수정
     * PUT /api/v1/teams/{teamId}/profile
     */
    @PutMapping("/{teamId}/profile")
    public ResponseEntity<TeamDetailDto.Response> updateProfile(
            @PathVariable Long teamId,
            @CurrentUserId Long userId,
            @RequestBody TeamDetailDto.UpdateProfileRequest request) {

        TeamDetailDto.Response response = teamDetailService.updateProfile(teamId, userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 팀 설정 수정
     * PUT /api/v1/teams/{teamId}/settings
     */
    @PutMapping("/{teamId}/settings")
    public ResponseEntity<TeamDetailDto.Response> updateSettings(
            @PathVariable Long teamId,
            @CurrentUserId Long userId,
            @RequestBody TeamDetailDto.UpdateSettingsRequest request) {

        TeamDetailDto.Response response = teamDetailService.updateSettings(teamId, userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 팀 통계 조회
     * GET /api/v1/teams/{teamId}/statistics
     */
    @GetMapping("/{teamId}/statistics")
    public ResponseEntity<TeamDetailDto.StatisticsResponse> getStatistics(
            @PathVariable Long teamId,
            @CurrentUserId Long userId) {

        TeamDetailDto.StatisticsResponse response = teamDetailService.getStatistics(teamId);
        return ResponseEntity.ok(response);
    }
}
