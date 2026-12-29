package jongwon.realworld.domain.comment;

import static java.util.Objects.requireNonNull;
import static org.springframework.util.Assert.state;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jongwon.realworld.domain.AbstractEntity;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(
    callSuper = true,
    exclude = {"article", "author"})
public class Comment extends AbstractEntity {

  private String body;

  @ManyToOne private Article article;

  @ManyToOne private Member author;

  public Comment(String body, Article article, Member author) {
    this.body = requireNonNull(body);
    this.article = requireNonNull(article);
    this.author = requireNonNull(author);
  }

  public void ensureAuthor(Member target) {
    if (!author.equals(target))
      throw new InvalidAuthorException("댓글을 작성한 사람이 아닙니다. 멤버 ID : " + target.getId());
  }

  public void ensureArticle(Article target) {
    state(article.equals(target), "이 게시물에 달린 댓글이 아닙니다.");
  }
}
