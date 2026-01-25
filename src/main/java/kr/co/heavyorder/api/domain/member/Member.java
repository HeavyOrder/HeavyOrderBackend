package kr.co.heavyorder.api.domain.member;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "members")
public class Member extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long id;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role;

    @Builder
    public Member(String email, String password, RoleType role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
