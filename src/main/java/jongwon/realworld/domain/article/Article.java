package jongwon.realworld.domain.article;

import static java.util.Objects.requireNonNull;
import static org.springframework.util.Assert.state;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import jongwon.realworld.domain.AbstractEntity;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Article extends AbstractEntity {

  @Embedded private Slug slug;
  private String title;
  private String description;
  @Lob private String body;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Member author;

  @ManyToMany
  @JoinTable(
      name = "article_tag",
      joinColumns = @JoinColumn(name = "article_id"),
      inverseJoinColumns = @JoinColumn(name = "tag_id"))
  private Set<Tag> tags = new HashSet<>();

  @ManyToMany
  @JoinTable(
      name = "article_favorite",
      joinColumns = @JoinColumn(name = "article_id"),
      inverseJoinColumns = @JoinColumn(name = "member_id"))
  private Set<Member> favorites = new HashSet<>();

  public Article(String title, String description, String body, Member author, Set<Tag> tags) {
    this.title = requireNonNull(title);
    this.slug = Slug.from(requireNonNull(title));
    this.description = requireNonNull(description);
    this.body = requireNonNull(body);
    this.author = requireNonNull(author);
    this.tags.addAll(tags);

    this.createdAt = LocalDateTime.now();
    this.modifiedAt = LocalDateTime.now();
  }

  public void updateArticle(String title, String description, String body) {
    this.title = requireNonNull(title);
    this.slug = Slug.from(requireNonNull(title));
    this.description = requireNonNull(description);
    this.body = requireNonNull(body);
    this.modifiedAt = LocalDateTime.now();
  }

  public void favorite(Member target) {
    ensureNotFavorited(target);
    this.favorites.add(target);
  }

  public void unfavorite(Member target) {
    ensureFavorited(target);
    this.favorites.remove(target);
  }

  public int getFavoriteCounts() {
    return this.favorites.size();
  }

  public boolean isFavorited(Member target) {
    return this.favorites.contains(target);
  }

  public void ensureNotFavorited(Member target) {
    state(!this.favorites.contains(target), "이미 좋아요 한 게시물 입니다.");
  }

  public void ensureFavorited(Member target) {
    state(this.favorites.contains(target), "좋아요 한 게시물이 아닙니다.");
  }

  public void ensureAuthor(Member target) {
    if (!author.equals(target))
      throw new InvalidAuthorException("댓글을 작성한 사람이 아닙니다. 멤버 ID : " + target.getId());
  }
}
