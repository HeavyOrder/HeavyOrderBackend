package kr.co.heavyorder.api.domain.work;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Table(name = "work_log")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkLog extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "work_log_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "writer_id", nullable = false)
    private Member writer;

    @Column(nullable = false, length = 200)
    private String location;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(nullable = false)
    private LocalDateTime dateTime;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, precision = 7, scale = 1)
    private BigDecimal workingHour;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "excavator_model_id")
    private ExcavatorModel excavatorModel;

    @Column(nullable = false)
    private boolean isBreaker = false;

    @OneToMany(mappedBy = "workLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkLogPhoto> photos = new ArrayList<>();

    @Builder
    public WorkLog(Member writer, String location, Double latitude, Double longitude, LocalDateTime dateTime, String description, BigDecimal workingHour, ExcavatorModel excavatorModel, boolean isBreaker) {
        this.writer = writer;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateTime = dateTime;
        this.description = description;
        this.workingHour = workingHour;
        this.excavatorModel = excavatorModel;
        this.isBreaker = isBreaker;
    }

    public void updateContents(String location, Double latitude, Double longitude, LocalDateTime dateTime, String description, BigDecimal workingHour, ExcavatorModel excavatorModel, boolean isBreaker) {
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateTime = dateTime;
        this.description = description;
        this.workingHour = workingHour;
        this.excavatorModel = excavatorModel;
        this.isBreaker = isBreaker;
    }

    public void addPhoto(WorkLogPhoto photo) {
        photos.add(photo);
        photo.assignTo(this);
    }

    public void removePhoto(WorkLogPhoto photo) {
        photos.remove(photo);
    }

    public boolean isOwnedBy(Member member) {
        return writer.getId().equals(member.getId());
    }
}
