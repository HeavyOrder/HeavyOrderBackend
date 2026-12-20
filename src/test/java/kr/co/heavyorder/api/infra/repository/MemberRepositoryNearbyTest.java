package kr.co.heavyorder.api.infra.repository;

import jakarta.persistence.EntityManager;
import kr.co.heavyorder.api.domain.common.GeoPoints;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.support.TestcontainersConfiguration;
import kr.co.heavyorder.api.web.dto.driver.RepairShopListResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 근처 정비소 검색을 앱 계산(기존 방식)에서 PostGIS 쿼리로 바꾼 뒤에도 결과가 같은지 실제 PostGIS에서 검증한다.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class MemberRepositoryNearbyTest {

    /**
     * 반경 경계 허용 오차 (미터).
     * <p>
     * 새 쿼리는 구체 기준(use_spheroid=false)으로 계산해 기존 Haversine과 같은 모델을 쓰지만,
     * 지구 반지름 상수가 다르다 (기존 GeoUtils 6,371,000m / PostGIS 6,371,008.8m).
     * 이 때문에 거리가 약 0.000138% 차이 나고(50km에서 약 7cm), 반경 경계에 아주 가까운 정비소는
     * 한쪽에만 포함될 수 있다. 경계에서 이 거리 이내인 정비소만 결과가 달라도 허용한다.
     * (타원체 기준이었다면 최대 0.24%, 50km에서 약 117m 차이가 나서 이 허용치로는 통과하지 못한다)
     */
    private static final double BOUNDARY_TOLERANCE_METERS = 1.0;

    private static final double EARTH_RADIUS_KM = 6371.0;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    private List<Long> excludedIds;

    @BeforeEach
    void setUp() {
        // 서울·수도권 박스 안에 무작위 정비소 3,000곳 (시드 고정)
        Random random = new Random(42);
        List<Member> members = new ArrayList<>();
        for (int i = 0; i < 3000; i++) {
            double lat = 37.20 + random.nextDouble() * 0.70;
            double lng = 126.60 + random.nextDouble() * 0.80;
            members.add(member("shop" + i, RoleType.REPAIR_SHOP, lat, lng));
        }
        // 검색 대상이 아니어야 하는 회원: 기사, 탈퇴한 정비소, 위치 없는 정비소 (강남역 바로 옆)
        Member driver = member("driver", RoleType.DRIVER, 37.4980, 127.0277);
        Member withdrawn = member("withdrawn", RoleType.REPAIR_SHOP, 37.4981, 127.0278);
        Member noLocation = member("no-location", RoleType.REPAIR_SHOP, null, null);
        members.addAll(List.of(driver, withdrawn, noLocation));
        memberRepository.saveAll(members);
        withdrawn.withdraw();
        excludedIds = List.of(driver.getId(), withdrawn.getId(), noLocation.getId());
        em.flush();
        em.clear();
    }

    static Stream<Arguments> searchConditions() {
        double[][] origins = {
                {37.4979, 127.0276}, // 강남역
                {37.5547, 126.9707}, // 서울역
                {37.6551, 127.0613}, // 노원역
                {37.2636, 127.0286}, // 수원 (데이터 박스 가장자리)
        };
        double[] radiiKm = {1, 5, 20, 50};
        List<Arguments> args = new ArrayList<>();
        for (double[] o : origins) {
            for (double r : radiiKm) {
                args.add(Arguments.of(o[0], o[1], r));
            }
        }
        return args.stream();
    }

    @ParameterizedTest(name = "lat={0}, lng={1}, radius={2}km")
    @MethodSource("searchConditions")
    void 기존_앱_계산과_같은_정비소를_같은_거리순으로_반환한다(double lat, double lng, double radiusKm) {
        double radiusMeters = radiusKm * 1000;

        List<RepairShopListResponseDTO> legacy = legacySearch(lat, lng, radiusKm);
        List<RepairShopListResponseDTO> postgis = memberRepository.findNearbyRepairShops(GeoPoints.of(lat, lng), radiusMeters).stream()
                .map(shop -> RepairShopListResponseDTO.from(shop, false))
                .toList();

        assertThat(legacy).as("검증할 데이터가 있어야 한다").isNotEmpty();

        // 1) 같은 정비소 집합. 한쪽에만 있는 정비소는 반경 경계에서 허용 오차 이내여야 한다
        Map<Long, Double> legacyMeters = legacyDistanceMeters(lat, lng);
        Set<Long> legacyIds = ids(legacy);
        Set<Long> postgisIds = ids(postgis);
        Set<Long> onlyOneSide = new HashSet<>(legacyIds);
        onlyOneSide.addAll(postgisIds);
        Set<Long> common = new HashSet<>(legacyIds);
        common.retainAll(postgisIds);
        onlyOneSide.removeAll(common);
        assertThat(onlyOneSide).allSatisfy(id ->
                assertThat(Math.abs(legacyMeters.get(id) - radiusMeters)).isLessThanOrEqualTo(BOUNDARY_TOLERANCE_METERS));

        // 2) 공통 정비소는 같은 거리순
        List<Long> legacyOrder = legacy.stream().map(RepairShopListResponseDTO::id).filter(common::contains).toList();
        List<Long> postgisOrder = postgis.stream().map(RepairShopListResponseDTO::id).filter(common::contains).toList();
        assertThat(postgisOrder).isEqualTo(legacyOrder);

        // 3) 같은 응답 거리(0.1km 반올림). 반올림 경계(xx.x50km)에서 허용 오차 이내인 경우만 다를 수 있다
        Map<Long, Double> legacyKm = toDistanceMap(legacy);
        for (RepairShopListResponseDTO shop : postgis) {
            if (!common.contains(shop.id()) || legacyKm.get(shop.id()) == shop.distanceKm()) {
                continue;
            }
            double meters = legacyMeters.get(shop.id());
            assertThat(Math.abs(meters % 100 - 50)).as("id=%d 반올림 경계가 아닌데 distanceKm가 다름", shop.id())
                    .isLessThanOrEqualTo(BOUNDARY_TOLERANCE_METERS);
        }
    }

    @Test
    void 기사_탈퇴한_정비소_위치_없는_정비소는_검색되지_않는다() {
        // 기사와 탈퇴한 정비소는 강남역에서 약 10~20m 거리에 있다
        List<NearbyRepairShop> result = memberRepository.findNearbyRepairShops(GeoPoints.of(37.4979, 127.0276), 1000);

        assertThat(result).isNotEmpty();
        assertThat(result).extracting(NearbyRepairShop::getId).doesNotContainAnyElementsOf(excludedIds);
    }

    @Test
    void 위치는_경도를_x_위도를_y로_저장하고_그_좌표로_검색된다() {
        double gangnamLat = 37.4979;
        double gangnamLng = 127.0276;
        Member shop = memberRepository.save(member("gangnam", RoleType.REPAIR_SHOP, gangnamLat, gangnamLng));
        em.flush();
        em.clear();

        // Java 쪽 Point: x=경도, y=위도
        Point point = GeoPoints.of(gangnamLat, gangnamLng);
        assertThat(point.getX()).isEqualTo(gangnamLng);
        assertThat(point.getY()).isEqualTo(gangnamLat);

        // DB에 저장된 값: ST_X=경도, ST_Y=위도
        Object[] stored = (Object[]) em.createNativeQuery(
                        "SELECT ST_X(location::geometry), ST_Y(location::geometry) FROM members WHERE member_id = :id")
                .setParameter("id", shop.getId())
                .getSingleResult();
        assertThat(((Number) stored[0]).doubleValue()).isEqualTo(gangnamLng);
        assertThat(((Number) stored[1]).doubleValue()).isEqualTo(gangnamLat);

        // 같은 좌표에서 10m 반경으로 검색하면 거리 0으로 찾아진다.
        // 어디서든 경도/위도가 뒤바뀌면 (위도 127도는 존재하지 않으므로) 찾지 못하거나 거리가 크게 달라진다.
        List<NearbyRepairShop> found = memberRepository.findNearbyRepairShops(GeoPoints.of(gangnamLat, gangnamLng), 10);
        assertThat(found).extracting(NearbyRepairShop::getId).containsExactly(shop.getId());
        assertThat(found.get(0).getDistanceMeters()).isLessThan(0.01);
    }

    // ===== 기존 방식(변경 전 DriverService + GeoUtils)을 그대로 옮긴 기준 구현 =====

    private List<RepairShopListResponseDTO> legacySearch(double lat, double lng, double radiusKm) {
        return memberRepository.findAll().stream()
                .filter(m -> m.getRole() == RoleType.REPAIR_SHOP && !m.isDeleted())
                .filter(shop -> shop.getLatitude() != null && shop.getLongitude() != null)
                .map(shop -> Map.entry(shop, haversineKm(lat, lng, shop.getLatitude(), shop.getLongitude())))
                .filter(e -> e.getValue() <= radiusKm)
                .sorted(Map.Entry.comparingByValue())
                .map(e -> new RepairShopListResponseDTO(e.getKey().getId(), e.getKey().getBusinessName(),
                        e.getKey().getAddress(), e.getKey().getPhoneNumber(),
                        Math.round(e.getValue() * 10.0) / 10.0, false))
                .toList();
    }

    private Map<Long, Double> legacyDistanceMeters(double lat, double lng) {
        Map<Long, Double> result = new HashMap<>();
        for (Member m : memberRepository.findAll()) {
            if (m.getLatitude() != null && m.getLongitude() != null) {
                result.put(m.getId(), haversineKm(lat, lng, m.getLatitude(), m.getLongitude()) * 1000);
            }
        }
        return result;
    }

    private static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // ===== helpers =====

    private static Member member(String name, RoleType role, Double lat, Double lng) {
        return Member.builder()
                .email(name + "@test.com")
                .password("pw")
                .role(role)
                .phoneNumber("010-0000-0000")
                .businessName(name)
                .address("주소 " + name)
                .latitude(lat)
                .longitude(lng)
                .build();
    }

    private static Set<Long> ids(List<RepairShopListResponseDTO> list) {
        Set<Long> ids = new HashSet<>();
        list.forEach(s -> ids.add(s.id()));
        return ids;
    }

    private static Map<Long, Double> toDistanceMap(List<RepairShopListResponseDTO> list) {
        Map<Long, Double> map = new HashMap<>();
        list.forEach(s -> map.put(s.id(), s.distanceKm()));
        return map;
    }
}
