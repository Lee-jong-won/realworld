package jongwon.realworld.domain.member;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public final class Image {

    public static final Pattern URL_PATTERN =
            Pattern.compile(
                    "^https?://([\\w-]+\\.)+[\\w-]+/[\\w./-]+\\.(jpg|svg)$"
            );
    private final String url;


    public Image(String url) {
        if (!URL_PATTERN.matcher(url).matches()) {
            throw new IllegalArgumentException("URL 형식이 바르지 않습니다: " + url);
        }
        this.url = url;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Image) obj;
        return Objects.equals(this.url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }

    @Override
    public String toString() {
        return "Image[" +
                "url=" + url + ']';
    }

}
