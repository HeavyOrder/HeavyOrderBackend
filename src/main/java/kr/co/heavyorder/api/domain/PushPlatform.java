package kr.co.heavyorder.api.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PushPlatform {
    ANDROID,
    IOS,
    WEB;

    @JsonCreator
    public static PushPlatform from(String value) {
        return PushPlatform.valueOf(value.toUpperCase());
    }
}
