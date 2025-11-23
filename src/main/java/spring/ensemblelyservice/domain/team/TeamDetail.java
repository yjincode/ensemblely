package spring.ensemblelyservice.domain.team;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 팀 상세 정보 엔티티
 * - Team과 1:1 매핑
 * - 팀 설정, 프로필, 통계 등 확장 정보 저장
 */
@Entity
@Table(name = "team_details")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TeamDetail {

    /**
     * Team ID와 동일 (1:1 관계)
     */
    @Id
    @Column(name = "team_id")
    private Long teamId;

    /**
     * 전체 멤버 목록 (빠른 조회용)
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "team_detail_members", joinColumns = @JoinColumn(name = "team_id"))
    @Column(name = "user_id")
    @Builder.Default
    private List<Long> memberIds = new ArrayList<>();

    // === 팀 프로필 ===

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "banner_image_url")
    private String bannerImageUrl;

    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    // === 팀 설정 ===

    /**
     * 팀 공개 범위 설정
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    @Builder.Default
    private TeamVisibility visibility = TeamVisibility.PRIVATE;

    /**
     * 악보 업로드 권한
     * - true: 모든 팀원 업로드 가능
     * - false: 리더만 업로드 가능
     */
    @Column(name = "allow_member_upload")
    @Builder.Default
    private Boolean allowMemberUpload = false;

    /**
     * 메모 작성 권한
     * - true: 모든 팀원 작성 가능
     * - false: 리더만 작성 가능
     */
    @Column(name = "allow_member_memo")
    @Builder.Default
    private Boolean allowMemberMemo = true;

    // === 팀 통계 (비정규화) ===

    @Column(name = "total_sheet_music_count")
    @Builder.Default
    private Integer totalSheetMusicCount = 0;

    @Column(name = "total_memo_count")
    @Builder.Default
    private Integer totalMemoCount = 0;

    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;

    // === 상태 관리 ===

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private EntityStatus status = EntityStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // === 비즈니스 메서드 ===

    public void updateProfile(String profileImageUrl, String bannerImageUrl, String introduction) {
        this.profileImageUrl = profileImageUrl;
        this.bannerImageUrl = bannerImageUrl;
        this.introduction = introduction;
    }

    public void updateSettings(TeamVisibility visibility, Boolean allowMemberUpload, Boolean allowMemberMemo) {
        this.visibility = visibility;
        this.allowMemberUpload = allowMemberUpload;
        this.allowMemberMemo = allowMemberMemo;
    }

    public void incrementSheetMusicCount() {
        this.totalSheetMusicCount++;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void incrementMemoCount() {
        this.totalMemoCount++;
        this.lastActivityAt = LocalDateTime.now();
    }

    // === 멤버 관리 메서드 ===

    /**
     * 멤버 추가
     */
    public void addMember(Long userId) {
        if (!memberIds.contains(userId)) {
            memberIds.add(userId);
        }
    }

    /**
     * 멤버 제거
     */
    public void removeMember(Long userId) {
        memberIds.remove(userId);
    }

    /**
     * 멤버 여부 확인
     */
    public boolean isMember(Long userId) {
        return memberIds.contains(userId);
    }

    /**
     * 전체 멤버 수
     */
    public int getMemberCount() {
        return memberIds.size();
    }
}
