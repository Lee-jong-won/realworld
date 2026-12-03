package jongwon.realworld.domain.article;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public record Slug(@Column(name = "slug", unique = true) String value) {

    private static final Pattern SLUG_PATTERN =
            Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

    public Slug {
        Objects.requireNonNull(value);

        if (!SLUG_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Slug 형식이 올바르지 않습니다: " + value
            );
        }
    }

    public static Slug from(String title) {
        String value = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        return new Slug(value);
    }
}
