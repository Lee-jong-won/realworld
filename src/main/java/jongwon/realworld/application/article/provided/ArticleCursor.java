package jongwon.realworld.application.article.provided;

import java.time.LocalDateTime;

public record ArticleCursor(LocalDateTime createdAt, Long id) {
  public ArticleCursor {
    if ((createdAt == null) || (id == null)) {
      throw new IllegalArgumentException("cursorCreatedAt과 cursorId는 함께 전달해야 합니다.");
    }
  }

  public static ArticleCursor of(LocalDateTime createdAt, Long id) {
    return createdAt == null && id == null ? null : new ArticleCursor(createdAt, id);
  }
}
