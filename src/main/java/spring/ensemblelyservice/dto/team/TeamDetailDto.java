package spring.ensemblelyservice.dto.team;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import spring.ensemblelyservice.domain.team.TeamVisibility;
import spring.ensemblelyservice.domain.team.TeamDetail;

import java.time.LocalDateTime;

public class TeamDetailDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long teamId;
        private String profileImageUrl;
        private String bannerImageUrl;
        private String introduction;
        private TeamVisibility visibility;
        private Boolean allowMemberUpload;
        private Boolean allowMemberMemo;
        private Integer totalSheetMusicCount;
        private Integer totalMemoCount;
        private LocalDateTime lastActivityAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(TeamDetail teamDetail) {
            return Response.builder()
                    .teamId(teamDetail.getTeamId())
                    .profileImageUrl(teamDetail.getProfileImageUrl())
                    .bannerImageUrl(teamDetail.getBannerImageUrl())
                    .introduction(teamDetail.getIntroduction())
                    .visibility(teamDetail.getVisibility())
                    .allowMemberUpload(teamDetail.getAllowMemberUpload())
                    .allowMemberMemo(teamDetail.getAllowMemberMemo())
                    .totalSheetMusicCount(teamDetail.getTotalSheetMusicCount())
                    .totalMemoCount(teamDetail.getTotalMemoCount())
                    .lastActivityAt(teamDetail.getLastActivityAt())
                    .createdAt(teamDetail.getCreatedAt())
                    .updatedAt(teamDetail.getUpdatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProfileRequest {
        private String profileImageUrl;
        private String bannerImageUrl;
        private String introduction;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateSettingsRequest {
        private TeamVisibility visibility;
        private Boolean allowMemberUpload;
        private Boolean allowMemberMemo;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticsResponse {
        private Integer totalSheetMusicCount;
        private Integer totalMemoCount;
        private LocalDateTime lastActivityAt;
    }
}
