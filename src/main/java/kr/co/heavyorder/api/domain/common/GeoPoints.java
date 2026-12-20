package kr.co.heavyorder.api.domain.common;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

/**
 * 위경도로 JTS Point를 만드는 유일한 지점.
 * <p>
 * JTS(그리고 PostGIS)의 Point는 (x=경도, y=위도) 순서다. 위도/경도 순서에 익숙한 코드에서
 * 직접 {@code new Coordinate(...)}를 호출하면 순서를 뒤바꾸기 쉬우므로, Point 생성은 반드시 이 클래스를 거친다.
 */
public final class GeoPoints {

    /** WGS84 경위도 좌표계. members.location 컬럼의 SRID와 같아야 한다. */
    public static final int SRID_WGS84 = 4326;

    private static final GeometryFactory FACTORY = new GeometryFactory(new PrecisionModel(), SRID_WGS84);

    private GeoPoints() {
    }

    /**
     * @return 위도나 경도가 없으면 null
     */
    public static Point of(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }
        return FACTORY.createPoint(new Coordinate(longitude, latitude));
    }
}
