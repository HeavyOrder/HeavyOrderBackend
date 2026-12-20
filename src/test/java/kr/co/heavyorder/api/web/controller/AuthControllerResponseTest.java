package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.support.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.aMapWithSize;

/**
 * 회원가입/로그인 응답이 엔티티가 아니라 MemberResponseDTO(= GET /user/me와 같은 형식)로 나가는지 검증한다.
 * 엔티티를 그대로 직렬화하면 password 해시, deleted 같은 내부 필드가 응답에 노출된다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AuthControllerResponseTest {

    /** MemberResponseDTO의 필드 수 */
    private static final int MEMBER_RESPONSE_FIELD_COUNT = 7;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private long excavatorModelId;

    @BeforeEach
    void setUp() {
        Long brandId = jdbcTemplate.queryForObject(
                "INSERT INTO excavator_brands (name, name_en) VALUES ('테스트브랜드', 'test-brand') RETURNING brand_id", Long.class);
        excavatorModelId = jdbcTemplate.queryForObject(
                "INSERT INTO excavator_models (brand_id, name, type, ton_weight, size_category) "
                        + "VALUES (?, 'TEST-01', 'CRAWLER', 1.7, 'SMALL') RETURNING model_id", Long.class, brandId);
    }

    @Test
    void 기사_회원가입_응답에_엔티티_내부_필드가_없다() throws Exception {
        mockMvc.perform(post("/auth/sign-up/machine-driver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"driver@test.com","password":"pass1234!","role":"DRIVER",
                                 "phoneNumber":"010-1111-2222","excavatorModelId":%d}
                                """.formatted(excavatorModelId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", aMapWithSize(MEMBER_RESPONSE_FIELD_COUNT)))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.deleted").doesNotExist())
                .andExpect(jsonPath("$.data.excavatorModel").doesNotExist())
                .andExpect(jsonPath("$.data.email").value("driver@test.com"))
                .andExpect(jsonPath("$.data.roleType").value("DRIVER"))
                .andExpect(jsonPath("$.data.excavatorModelId").value(excavatorModelId))
                .andExpect(jsonPath("$.data.excavatorModelName").value("TEST-01"))
                .andExpect(jsonPath("$.data.excavatorBrandName").value("테스트브랜드"));
    }

    @Test
    void 정비소_회원가입_응답에_엔티티_내부_필드가_없다() throws Exception {
        mockMvc.perform(post("/auth/sign-up/repair-shop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"shop@test.com","password":"pass1234!","role":"REPAIR_SHOP",
                                 "phoneNumber":"010-3333-4444","businessName":"테스트공업사","address":"서울",
                                 "latitude":37.49,"longitude":127.02}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", aMapWithSize(MEMBER_RESPONSE_FIELD_COUNT)))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.location").doesNotExist())
                .andExpect(jsonPath("$.data.roleType").value("REPAIR_SHOP"))
                .andExpect(jsonPath("$.data.businessName").value("테스트공업사"));
    }

    @Test
    void 공급사_회원가입_응답에_엔티티_내부_필드가_없다() throws Exception {
        mockMvc.perform(post("/auth/sign-up/supplier-company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"supplier@test.com","password":"pass1234!","role":"SUPPLIER",
                                 "phoneNumber":"010-5555-6666","businessName":"테스트공급사","address":"부산"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", aMapWithSize(MEMBER_RESPONSE_FIELD_COUNT)))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.roleType").value("SUPPLIER"));
    }

    @Test
    void 로그인_응답은_내_정보_조회와_같은_형식이고_password가_없다() throws Exception {
        mockMvc.perform(post("/auth/sign-up/machine-driver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"login@test.com","password":"pass1234!","role":"DRIVER",
                                 "phoneNumber":"010-1111-2222","excavatorModelId":%d}
                                """.formatted(excavatorModelId)))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"login@test.com","password":"pass1234!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        String loginBody = login.getResponse().getContentAsString();

        // 클라이언트가 로그인 직후 호출하는 GET /user/me와 응답 본문이 같아야 한다
        mockMvc.perform(get("/user/me").session(session))
                .andExpect(status().isOk())
                .andExpect(content().json(loginBody, true));
    }
}
