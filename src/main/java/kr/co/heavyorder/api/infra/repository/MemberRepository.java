package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);
    List<Member> findByBusinessNameContaining(String keyword);
    boolean existsByEmail(String email);
}
