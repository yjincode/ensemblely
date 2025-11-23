package spring.ensemblelyservice.domain.team;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "teams", indexes = {
    @Index(name = "idx_team_leader_id", columnList = "team_leader_id")
})
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_searchable", nullable = false)
    @Builder.Default
    private boolean searchable = false;

    @Column(name = "team_leader_id", nullable = false)
    private Long teamLeaderId;  // 팀장 User ID (리더는 1명만)

    @Column(name = "member_count", nullable = false)
    @Builder.Default
    private int memberCount = 1;  // 팀 멤버 수 (리더 포함)

    // 상태 관리 필드
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private EntityStatus status = EntityStatus.ACTIVE;

    @Column(name = "status_changed_at")
    private LocalDateTime statusChangedAt;

    @Column(name = "status_changed_by")
    private Long statusChangedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // === 편의 메서드 ===

    /**
     * 검색 허용 여부 변경
     */
    public void updateSearchable(Boolean searchable) {
        if (searchable != null) {
            this.searchable = searchable;
        }
    }

    /**
     * 팀장 여부 확인
     */
    public boolean isLeader(Long userId) {
        return teamLeaderId.equals(userId);
    }

    /**
     * 리더 변경
     */
    public void changeLeader(Long newLeaderId) {
        this.teamLeaderId = newLeaderId;
    }

    /**
     * 멤버 수 증가
     */
    public void incrementMemberCount() {
        this.memberCount++;
    }

    /**
     * 멤버 수 감소
     */
    public void decrementMemberCount() {
        if (this.memberCount > 1) {
            this.memberCount--;
        }
    }

    // === 상태 관리 메서드 ===

    /**
     * 팀 활성 상태 확인
     */
    public boolean isActive() {
        return status == EntityStatus.ACTIVE;
    }

    /**
     * 팀 삭제 상태 확인
     */
    public boolean isDeleted() {
        return status == EntityStatus.DELETED;
    }

    /**
     * 팀을 삭제 상태로 변경
     * @param deletedBy 삭제를 수행한 사용자 ID
     */
    public void markAsDeleted(Long deletedBy) {
        this.status = EntityStatus.DELETED;
        this.statusChangedAt = LocalDateTime.now();
        this.statusChangedBy = deletedBy;
    }

    /**
     * 팀을 활성 상태로 복구
     * @param restoredBy 복구를 수행한 사용자 ID
     */
    public void restore(Long restoredBy) {
        this.status = EntityStatus.ACTIVE;
        this.statusChangedAt = LocalDateTime.now();
        this.statusChangedBy = restoredBy;
    }
}
