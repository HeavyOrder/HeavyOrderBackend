package kr.co.heavyorder.api.domain;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "push_token")
public class PushToken extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "token_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Member member;

    @Column(nullable = false, length = 1000)
    private String token;

    @Enumerated(EnumType.STRING)
    private PushPlatform platform;

    @Builder
    public PushToken(Member member, String token, PushPlatform platform) {
        this.member = member;
        this.token = token;
        this.platform = platform;
    }
}
