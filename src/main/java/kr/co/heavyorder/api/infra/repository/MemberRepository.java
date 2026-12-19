package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Member> findByRole(RoleType role);
    Optional<Member> findByEmailAndDeletedFalse(String email);
    boolean existsByEmailAndDeletedFalse(String email);
    List<Member> findByRoleAndDeletedFalse(RoleType role);

    /**
     * 반경 안의 정비소를 가까운 순으로 조회한다.
     * <p>
     * ST_DWithin, &lt;-&gt;, ST_Distance 같은 PostGIS 공간 함수와 연산자는 JPQL/QueryDSL이 지원하지 않아 네이티브 쿼리를 쓴다.
     * 대가로 PostgreSQL(PostGIS)에 종속되고, 컬럼명/타입 오류는 컴파일이 아니라 실행 시점에 드러난다
     * (MemberRepositoryNearbyTest가 실제 PostGIS에서 검증).
     * <p>
     * 거리는 구체 기준(use_spheroid=false)으로 계산한다. 기존 앱 계산(Haversine, 구체)과 결과를 같게 유지하기 위함이다.
     * geography 기본값인 WGS84 타원체 계산이 더 정확하지만, 실측 시 구체와 최대 0.24% 차이가 나서
     * 반경 경계의 정비소와 distanceKm 값이 바뀐다. 이 PR은 성능 개선이라 결과를 바꾸지 않는다.
     * (&lt;-&gt; 연산자는 geography에서 원래 구체 거리를 쓴다)
     *
     * @param here         검색 지점. GeoPoints.of(위도, 경도)로 만든다.
     * @param radiusMeters 검색 반경 (미터)
     */
    @Query(value = """
            SELECT m.member_id                   AS id,
                   m.business_name               AS businessName,
                   m.address                     AS address,
                   m.phone_number                AS phoneNumber,
                   ST_Distance(m.location, p.here, false) AS distanceMeters
            FROM members m,
                 (SELECT CAST(:here AS geography) AS here) p
            WHERE m.role = 'REPAIR_SHOP'
              AND m.deleted = false
              AND ST_DWithin(m.location, p.here, :radiusMeters, false)
            ORDER BY m.location <-> p.here, m.member_id
            """, nativeQuery = true)
    List<NearbyRepairShop> findNearbyRepairShops(@Param("here") Point here, @Param("radiusMeters") double radiusMeters);
}
