package spring.ensemblelyservice.domain.auth;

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

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_email_provider", columnNames = {"email", "auth_provider"})
        }
)
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String socialId;

    @Column
    private String email;

    @Column
    private String username;

    private String nickname;

    @Column
    private String password;

    @Enumerated(EnumType.STRING)
    private AuthProviderEnum authProvider;

    @Column(length = 500)
    private String profileImageUrl;

    // 소속 팀 ID 목록 (빠른 조회용)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_teams", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "team_id")
    @Builder.Default
    private List<Long> teamIds = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * 팀 추가
     */
    public void addTeam(Long teamId) {
        if (!teamIds.contains(teamId)) {
            teamIds.add(teamId);
        }
    }

    /**
     * 팀 제거
     */
    public void removeTeam(Long teamId) {
        teamIds.remove(teamId);
    }

    /**
     * 팀 소속 여부 확인
     */
    public boolean belongsToTeam(Long teamId) {
        return teamIds.contains(teamId);
    }
}
