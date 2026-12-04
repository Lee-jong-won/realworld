package jongwon.realworld.domain.article;

import jakarta.persistence.*;
import jongwon.realworld.domain.AbstractEntity;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.Objects.requireNonNull;
import static org.springframework.util.Assert.state;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(callSuper = true, exclude = {"tags", "favorites"})
public class Article extends AbstractEntity {

    @Embedded
    private Slug slug;
    private String title;
    private String description;
    private String body;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    @ManyToOne(optional = false)
    private Member author;

    @ManyToMany
    @JoinTable(name = "article_tag",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "article_favorite",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "memder_id")
    )
    private Set<Member> favorites = new HashSet<>();

    public Article(String title, String description, String body, Member author, Set<Tag> tags){
        this.title = requireNonNull(title);
        this.slug = Slug.from(title);
        this.description = requireNonNull(description);
        this.body = requireNonNull(body);
        this.author = requireNonNull(author);
        this.tags.addAll(tags);

        this.createdAt = LocalDateTime.now();
        this.modifiedAt = LocalDateTime.now();
    }

    public void updateArticle(String title, String description, String body){
        if(title != null) {
            this.title = title;
            this.slug = Slug.from(title);
        }
        if(description != null)
            this.description = description;
        if(body != null)
            this.body = body;
    }

    public void favorite(Member target){
        ensureNotFavorited(target);
        this.favorites.add(target);
    }

    public void unfavorite(Member target){
        ensureFavorited(target);
        this.favorites.remove(target);
    }

    public int getFavoriteCounts(){
        return this.favorites.size();
    }

    public boolean isFavorited(Member target){
        return this.favorites.contains(target);
    }

    public void ensureNotFavorited(Member target){
        state(!this.favorites.contains(target), "이미 좋아요 한 게시물 입니다.");
    }

    public void ensureFavorited(Member target){
        state(this.favorites.contains(target), "좋아요 한 게시물이 아닙니다.");
    }

    public void ensureAuthor(Member target){
        if(!author.equals(target)) throw new InvalidAuthorException("댓글을 작성한 사람이 아닙니다. 멤버 ID : " + target.getId());
    }

}
