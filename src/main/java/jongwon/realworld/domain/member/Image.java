package jongwon.realworld.domain.member;

import jakarta.persistence.Embeddable;

import java.util.regex.Pattern;

@Embeddable
public record Image(String url) {

    public static final Pattern URL_PATTERN =
            Pattern.compile(
                    "^https?://([\\w-]+\\.)+[\\w-]+/[\\w./-]+\\.(jpg|svg)$"
            );

    public Image {
        if(!URL_PATTERN.matcher(url).matches()){
            throw new IllegalArgumentException("URL 형식이 바르지 않습니다: " + url);
        }
    }
}
