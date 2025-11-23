package spring.ensemblelyservice.service.team;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.ensemblelyservice.domain.team.Team;
import spring.ensemblelyservice.domain.team.TeamDetail;
import spring.ensemblelyservice.dto.team.TeamDetailDto;
import spring.ensemblelyservice.exception.ForbiddenException;
import spring.ensemblelyservice.exception.NotFoundException;
import spring.ensemblelyservice.repository.TeamDetailRepository;
import spring.ensemblelyservice.repository.TeamRepository;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TeamDetailService {

    private final TeamDetailRepository teamDetailRepository;
    private final TeamRepository teamRepository;

    @Cacheable(value = "teamDetail", key = "#teamId")
    public TeamDetailDto.Response getTeamDetail(Long teamId, Long userId) {
        TeamDetail teamDetail = teamDetailRepository.findByTeamId(teamId)
                .orElseGet(() -> createDefaultTeamDetail(teamId));

        return TeamDetailDto.Response.from(teamDetail);
    }

    @Transactional
    @CacheEvict(value = "teamDetail", key = "#teamId")
    public TeamDetailDto.Response updateProfile(
            Long teamId, Long userId, TeamDetailDto.UpdateProfileRequest request) {

        validateLeader(teamId, userId);

        TeamDetail teamDetail = teamDetailRepository.findByTeamId(teamId)
                .orElseThrow(() -> new NotFoundException("팀 상세 정보를 찾을 수 없습니다"));

        teamDetail.updateProfile(
                request.getProfileImageUrl(),
                request.getBannerImageUrl(),
                request.getIntroduction()
        );

        TeamDetail updated = teamDetailRepository.save(teamDetail);
        return TeamDetailDto.Response.from(updated);
    }

    @Transactional
    @CacheEvict(value = "teamDetail", key = "#teamId")
    public TeamDetailDto.Response updateSettings(
            Long teamId, Long userId, TeamDetailDto.UpdateSettingsRequest request) {

        validateLeader(teamId, userId);

        TeamDetail teamDetail = teamDetailRepository.findByTeamId(teamId)
                .orElseThrow(() -> new NotFoundException("팀 상세 정보를 찾을 수 없습니다"));

        teamDetail.updateSettings(
                request.getVisibility(),
                request.getAllowMemberUpload(),
                request.getAllowMemberMemo()
        );

        TeamDetail updated = teamDetailRepository.save(teamDetail);
        return TeamDetailDto.Response.from(updated);
    }

    public TeamDetailDto.StatisticsResponse getStatistics(Long teamId) {
        TeamDetail teamDetail = teamDetailRepository.findByTeamId(teamId)
                .orElseThrow(() -> new NotFoundException("팀 상세 정보를 찾을 수 없습니다"));

        return TeamDetailDto.StatisticsResponse.builder()
                .totalSheetMusicCount(teamDetail.getTotalSheetMusicCount())
                .totalMemoCount(teamDetail.getTotalMemoCount())
                .lastActivityAt(teamDetail.getLastActivityAt())
                .build();
    }

    @Transactional
    public TeamDetail createDefaultTeamDetail(Long teamId) {
        log.info("팀 상세 정보 생성 - teamId: {}", teamId);

        TeamDetail teamDetail = TeamDetail.builder()
                .teamId(teamId)
                .build();

        return teamDetailRepository.save(teamDetail);
    }

    private void validateLeader(Long teamId, Long userId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("팀을 찾을 수 없습니다"));

        if (!team.isLeader(userId)) {
            throw new ForbiddenException("팀 리더만 이 작업을 수행할 수 있습니다");
        }
    }
}
