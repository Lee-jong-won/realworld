package jongwon.realworld.domain.comment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.AbstractEntity;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

import static java.util.Objects.requireNonNull;
import static org.springframework.util.Assert.state;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(callSuper = true, exclude = {"article", "author"})
public class Comment extends AbstractEntity {

    @Column(nullable = false)
    private String body;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Article article;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Member author;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public Comment(String body, Article article, Member author){
        this.body = requireNonNull(body);
        this.article = requireNonNull(article);
        this.author = requireNonNull(author);

        this.createdAt = LocalDateTime.now();
        this.modifiedAt = LocalDateTime.now();
    }

    public void ensureAuthor(Member target){
        if(!author.equals(target)) throw new InvalidAuthorException("댓글을 작성한 사람이 아닙니다. 멤버 ID : " + target.getId());
    }

    public void ensureArticle(Article target){
        state(article.equals(target), "이 게시물에 달린 댓글이 아닙니다.");
    }
}
