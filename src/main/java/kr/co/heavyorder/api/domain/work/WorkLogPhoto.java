package kr.co.heavyorder.api.domain.work;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "work_log_photo")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkLogPhoto extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "work_log_photo_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_log_id", nullable = false)
    private WorkLog workLog;

    @Column(nullable = false, length = 500)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkLogPhotoType type;

    private LocalDateTime takenAt;

    @Builder
    private WorkLogPhoto(String url, WorkLogPhotoType type, LocalDateTime takenAt) {
        this.url = url;
        this.type = type;
        this.takenAt = takenAt;
    }

    void assignTo(WorkLog workLog) {
        this.workLog = workLog;
    }

    public boolean isOwnedBy(Member member) {
        return workLog.getWriter().getId().equals(member.getId());
    }
}
