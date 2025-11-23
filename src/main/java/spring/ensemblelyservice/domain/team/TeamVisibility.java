package spring.ensemblelyservice.domain.team;

/**
 * 팀 공개 범위
 */
public enum TeamVisibility {
    PRIVATE,     // 팀 멤버만 조회 가능
    TEAM,        // 초대 받은 사용자만 조회 가능
    PUBLIC       // 전체 공개
}
