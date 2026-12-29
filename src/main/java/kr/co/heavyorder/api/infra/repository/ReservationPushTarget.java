package kr.co.heavyorder.api.infra.repository;

/**
 * 예약 생성 푸시에 필요한 값만 담은 조회 결과.
 * 엔티티가 아니라 값으로 받으므로 조회가 끝난 뒤(트랜잭션 밖)에 꺼내 써도 지연 로딩이 일어나지 않는다.
 */
public record ReservationPushTarget(Long repairShopId, String driverPhoneNumber) {
}
