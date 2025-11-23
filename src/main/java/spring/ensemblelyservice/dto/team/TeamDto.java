package spring.ensemblelyservice.dto.team;

import lombok.Builder;
import lombok.Getter;
import spring.ensemblelyservice.domain.team.Team;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 팀 관련 DTO 모음
 */
public class TeamDto {

    @Getter
    @Builder
    public static class CreateRequest {
        private String name;
        private String description;
        @Builder.Default
        private Boolean searchable = false;
    }

    @Getter
    @Builder
    public static class JoinRequest {
        private Long teamId;
    }

    @Getter
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private Long teamLeaderId;
        private boolean searchable;
        private int memberCount;
        private LocalDateTime createdAt;
        private boolean isCurrentUserLeader;
        private List<MemberInfo> members;

        /**
         * 기본 응답 생성
         */
        public static Response from(Team team, Long currentUserId) {
            return Response.builder()
                    .id(team.getId())
                    .name(team.getName())
                    .description(team.getDescription())
                    .searchable(team.isSearchable())
                    .teamLeaderId(team.getTeamLeaderId())
                    .memberCount(team.getMemberCount())
                    .createdAt(team.getCreatedAt())
                    .isCurrentUserLeader(team.isLeader(currentUserId))
                    .members(List.of())
                    .build();
        }

        /**
         * 멤버 목록을 포함한 응답 생성
         */
        public static Response fromWithMembers(Team team, Long currentUserId, List<MemberInfo> members) {
            return Response.builder()
                    .id(team.getId())
                    .name(team.getName())
                    .description(team.getDescription())
                    .searchable(team.isSearchable())
                    .teamLeaderId(team.getTeamLeaderId())
                    .memberCount(team.getMemberCount())
                    .createdAt(team.getCreatedAt())
                    .isCurrentUserLeader(team.isLeader(currentUserId))
                    .members(members)
                    .build();
        }
    }

    @Getter
    @Builder
    public static class ListResponse {
        private Long id;
        private String name;
        private String description;
        private boolean searchable;
        private int memberCount;
        private LocalDateTime createdAt;

        public static ListResponse from(Team team) {
            return ListResponse.builder()
                    .id(team.getId())
                    .name(team.getName())
                    .description(team.getDescription())
                    .searchable(team.isSearchable())
                    .memberCount(team.getMemberCount())
                    .createdAt(team.getCreatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    public static class MemberInfo {
        private Long userId;
        private String nickname;
        private boolean isLeader;
        private String role;  // ADMIN, MEMBER
        private LocalDateTime joinedAt;

        public static MemberInfo of(Long userId, String nickname, boolean isLeader, String role, LocalDateTime joinedAt) {
            return MemberInfo.builder()
                    .userId(userId)
                    .nickname(nickname)
                    .isLeader(isLeader)
                    .role(role)
                    .joinedAt(joinedAt)
                    .build();
        }
    }

    // === 응답 Response DTO ===

    @Getter
    @Builder
    public static class CreateTeamResponse {
        private boolean success;
        private String message;
        private Response team;
    }

    @Getter
    @Builder
    public static class JoinTeamResponse {
        private boolean success;
        private String message;
        private Response team;
    }

    @Getter
    @Builder
    public static class ApproveMemberResponse {
        private boolean success;
        private String message;
        private Response team;
    }

    @Getter
    @Builder
    public static class GetTeamsResponse {
        private boolean success;
        private String message;
        private List<ListResponse> teams;
    }

    @Getter
    @Builder
    public static class GetTeamDetailResponse {
        private boolean success;
        private String message;
        private Response team;
    }
}
