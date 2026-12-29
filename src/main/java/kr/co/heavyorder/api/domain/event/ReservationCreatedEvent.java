package kr.co.heavyorder.api.domain.event;

/**
 * 예약 생성 이벤트.
 * 리스너가 커밋 이후 다른 스레드에서 실행되므로 엔티티 대신 ID만 담는다.
 * (엔티티를 넘기면 영속성 컨텍스트가 없는 스레드에서 지연 로딩이 LazyInitializationException을 낸다)
 */
public record ReservationCreatedEvent(Long reservationId) {
}
