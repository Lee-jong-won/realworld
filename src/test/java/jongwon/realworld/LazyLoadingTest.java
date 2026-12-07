package jongwon.realworld;

import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.domain.follow.Follow;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LazyLoadingTest {
    
    @Test
    void Article() throws NoSuchFieldException {
        ManyToOne mapping1 = Article.class
                .getDeclaredField("author")
                .getAnnotation(ManyToOne.class);

        ManyToMany mapping2 = Article.class
                .getDeclaredField("tags")
                .getAnnotation(ManyToMany.class);

        ManyToMany mapping3 = Article.class
                .getDeclaredField("favorites")
                .getAnnotation(ManyToMany.class);

        assertThat(mapping1.fetch()).isEqualTo(FetchType.LAZY);
        assertThat(mapping2.fetch()).isEqualTo(FetchType.LAZY);
        assertThat(mapping3.fetch()).isEqualTo(FetchType.LAZY);
    }

    @Test
    void Follow() throws NoSuchFieldException {
        ManyToOne mapping1 = Follow.class
                .getDeclaredField("followee")
                .getAnnotation(ManyToOne.class);

        ManyToOne mapping2 = Follow.class
                .getDeclaredField("follower")
                .getAnnotation(ManyToOne.class);

        assertThat(mapping1.fetch()).isEqualTo(FetchType.LAZY);
        assertThat(mapping2.fetch()).isEqualTo(FetchType.LAZY);
    }

    @Test
    void Comment() throws NoSuchFieldException {
        ManyToOne mapping1 = Comment.class
                .getDeclaredField("author")
                .getAnnotation(ManyToOne.class);

        ManyToOne mapping2 = Comment.class
                .getDeclaredField("article")
                .getAnnotation(ManyToOne.class);

        assertThat(mapping1.fetch()).isEqualTo(FetchType.LAZY);
        assertThat(mapping2.fetch()).isEqualTo(FetchType.LAZY);
    }
    
}
