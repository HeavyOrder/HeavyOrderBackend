package kr.co.heavyorder.api.infra.repository;

/**
 * 근처 정비소 검색 결과 프로젝션. 목록 응답에 필요한 컬럼만 조회한다.
 * (엔티티 전체를 불러오면 영속성 컨텍스트 스냅샷과 EAGER 연관까지 만들어져 비용이 커진다)
 */
public interface NearbyRepairShop {
    Long getId();

    String getBusinessName();

    String getAddress();

    String getPhoneNumber();

    /** 검색 지점으로부터의 거리 (미터, 구체 기준. 기존 Haversine 계산과 맞춘다) */
    double getDistanceMeters();
}
