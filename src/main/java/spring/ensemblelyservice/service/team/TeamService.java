package spring.ensemblelyservice.service.team;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.ensemblelyservice.domain.auth.User;
import spring.ensemblelyservice.domain.team.Team;
import spring.ensemblelyservice.domain.team.TeamAdmin;
import spring.ensemblelyservice.domain.team.TeamDetail;
import spring.ensemblelyservice.dto.team.TeamDto;
import spring.ensemblelyservice.exception.ConflictException;
import spring.ensemblelyservice.exception.ForbiddenException;
import spring.ensemblelyservice.exception.NotFoundException;
import spring.ensemblelyservice.repository.TeamAdminRepository;
import spring.ensemblelyservice.repository.TeamDetailRepository;
import spring.ensemblelyservice.repository.TeamRepository;
import spring.ensemblelyservice.repository.UserRepository;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamAdminRepository teamAdminRepository;
    private final TeamDetailRepository teamDetailRepository;
    private final UserRepository userRepository;

    public TeamDto.CreateTeamResponse createTeam(Long userId, TeamDto.CreateRequest request) {
        log.info("팀 생성 요청 - userId: {}, teamName: {}", userId, request.getName());

        // 1. 팀 생성
        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .searchable(Boolean.TRUE.equals(request.getSearchable()))
                .teamLeaderId(userId)
                .build();

        Team savedTeam = teamRepository.save(team);

        // 2. 팀 생성자를 관리자로 TeamAdmin에 추가
        TeamAdmin teamAdmin = TeamAdmin.builder()
                .teamId(savedTeam.getId())
                .userId(userId)
                .build();
        teamAdminRepository.save(teamAdmin);

        // 3. TeamDetail 생성 및 멤버 추가
        TeamDetail teamDetail = TeamDetail.builder()
                .teamId(savedTeam.getId())
                .build();
        teamDetail.addMember(userId);
        teamDetailRepository.save(teamDetail);

        // 4. User의 teamIds에 팀 ID 추가
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다"));
        user.addTeam(savedTeam.getId());
        userRepository.save(user);

        log.info("팀 생성 완료 - teamId: {}, leaderId: {}", savedTeam.getId(), userId);

        return TeamDto.CreateTeamResponse.builder()
                .success(true)
                .message("팀이 성공적으로 생성되었습니다")
                .team(TeamDto.Response.from(savedTeam, userId))
                .build();
    }

    public TeamDto.JoinTeamResponse joinTeam(Long userId, Long teamId) {
        log.info("팀 가입 요청 - userId: {}, teamId: {}", userId, teamId);

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀을 찾을 수 없습니다"));

        TeamDetail teamDetail = teamDetailRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀 상세 정보를 찾을 수 없습니다"));

        // 이미 멤버인지 확인
        if (teamDetail.isMember(userId)) {
            throw new ConflictException("이미 해당 팀의 멤버입니다");
        }

        // TeamDetail에 멤버 추가
        teamDetail.addMember(userId);
        teamDetailRepository.save(teamDetail);

        // User의 teamIds에 팀 ID 추가
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다"));
        user.addTeam(teamId);
        userRepository.save(user);

        // 팀 멤버 수 증가
        team.incrementMemberCount();
        teamRepository.save(team);

        log.info("팀 가입 완료 - userId: {}, teamId: {}", userId, teamId);

        return TeamDto.JoinTeamResponse.builder()
                .success(true)
                .message("팀 가입이 완료되었습니다")
                .team(TeamDto.Response.from(team, userId))
                .build();
    }

    /**
     * 팀의 전체 멤버 목록 조회
     */
    @Transactional(readOnly = true)
    public List<Long> getTeamMembers(Long teamId) {
        TeamDetail teamDetail = teamDetailRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀 상세 정보를 찾을 수 없습니다"));
        return teamDetail.getMemberIds();
    }

    /**
     * 관리자 추가 (리더만 가능)
     */
    public void addAdmin(Long requesterId, Long teamId, Long targetUserId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀을 찾을 수 없습니다"));

        // 리더만 관리자 추가 가능
        if (!team.isLeader(requesterId)) {
            throw new ForbiddenException("리더만 관리자를 추가할 수 있습니다");
        }

        // 이미 관리자인지 확인
        if (teamAdminRepository.existsByTeamIdAndUserId(teamId, targetUserId)) {
            throw new ConflictException("이미 관리자입니다");
        }

        TeamAdmin teamAdmin = TeamAdmin.builder()
                .teamId(teamId)
                .userId(targetUserId)
                .build();
        teamAdminRepository.save(teamAdmin);

        log.info("관리자 추가 완료 - teamId: {}, targetUserId: {}", teamId, targetUserId);
    }

    /**
     * 관리자 제거 (리더만 가능)
     */
    public void removeAdmin(Long requesterId, Long teamId, Long targetUserId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀을 찾을 수 없습니다"));

        // 리더만 관리자 제거 가능
        if (!team.isLeader(requesterId)) {
            throw new ForbiddenException("리더만 관리자를 제거할 수 있습니다");
        }

        // 리더는 관리자에서 제거 불가
        if (team.isLeader(targetUserId)) {
            throw new ForbiddenException("리더는 관리자에서 제거할 수 없습니다");
        }

        teamAdminRepository.deleteByTeamIdAndUserId(teamId, targetUserId);

        log.info("관리자 제거 완료 - teamId: {}, targetUserId: {}", teamId, targetUserId);
    }

    /**
     * 관리자 여부 확인
     */
    @Transactional(readOnly = true)
    public boolean isAdmin(Long teamId, Long userId) {
        return teamAdminRepository.existsByTeamIdAndUserId(teamId, userId);
    }

    @Transactional(readOnly = true)
    public TeamDto.GetTeamsResponse getUserTeams(Long userId) {
        log.info("사용자 팀 목록 조회 - userId: {}", userId);

        List<Team> teams = teamRepository.findTeamsByUserId(userId);
        List<TeamDto.ListResponse> teamList = teams.stream()
                .map(TeamDto.ListResponse::from)
                .toList();

        return TeamDto.GetTeamsResponse.builder()
                .success(true)
                .message("팀 목록 조회 완료")
                .teams(teamList)
                .build();
    }

    @Transactional(readOnly = true)
    public Team findById(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀을 찾을 수 없습니다"));
    }
}
