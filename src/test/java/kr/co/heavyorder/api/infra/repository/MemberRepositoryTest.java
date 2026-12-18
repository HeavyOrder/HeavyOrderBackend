package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.member.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kr.co.heavyorder.api.support.TestcontainersConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class MemberRepositoryTest {
    @Autowired
    private MemberRepository memberRepository;

//    @Test
//    void findByEmail() {
//        Member findMember = memberRepository.findByEmail("supplier@test.com").orElse(null);
//        assertThat(findMember.getBusinessName()).isEqualTo("공급사");
//    }
//
//    @Test
//    void existsByEmail() {
//        assertThat(memberRepository.existsByEmail("shop@test.com")).isTrue();
//    }
}
