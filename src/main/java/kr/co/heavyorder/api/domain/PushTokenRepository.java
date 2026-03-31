package kr.co.heavyorder.api.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PushTokenRepository extends JpaRepository<PushToken, Long> {
    List<PushToken> findByMemberId(Long memberId);
    Optional<PushToken> findByMemberIdAndToken(Long memberId, String token);
    void deleteByMemberIdAndToken(Long memberId, String token);
    void deleteAllByMemberId(Long memberId);
}
