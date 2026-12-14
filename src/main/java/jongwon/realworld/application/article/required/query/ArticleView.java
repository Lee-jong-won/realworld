package jongwon.realworld.application.article.required.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

import lombok.Getter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

@Subselect(
        """
        select a.id,
               a.slug,
               a.title,
               a.description,
               a.body,
               a.created_at,
               a.modified_at,
               a.author_id,
               m.username as author_name,
               m.bio,
                (
                    select count(*)
                    from article_favorite af
                    where af.article_id = a.id
                ) as favorites_count
               from article a join member m on m.id = a.author_id
    """)
@Entity
@Immutable
@Synchronize({"member", "article", "article_favorite"})
@Getter
public class ArticleView {
  @Id private Long id;

  private String slug;
  private String title;
  private String description;
  private String body;
  private LocalDateTime createdAt;
  private LocalDateTime modifiedAt;

  private long favoritesCount;

  private Long authorId;
  private String authorName;
  private String bio;
}
