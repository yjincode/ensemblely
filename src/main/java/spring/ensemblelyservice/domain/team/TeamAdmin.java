package spring.ensemblelyservice.domain.team;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 팀 관리자 엔티티
 * - 관리자 권한 체크용 (악보 추가/수정/삭제)
 * - 리더도 포함
 */
@Entity
@Table(name = "team_admins", indexes = {
    @Index(name = "idx_team_admin_team_id", columnList = "team_id"),
    @Index(name = "idx_team_admin_user_id", columnList = "user_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_team_admin", columnNames = {"team_id", "user_id"})
})
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamAdmin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", nullable = false)
    private Long teamId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
