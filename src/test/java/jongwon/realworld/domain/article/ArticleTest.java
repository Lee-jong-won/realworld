package jongwon.realworld.domain.article;

import jongwon.realworld.domain.member.Member;
import org.junit.jupiter.api.Test;

import static jongwon.realworld.domain.article.ArticleFixture.createArticle;
import static jongwon.realworld.domain.member.MemberFixture.createMember;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArticleTest {

    @Test
    void updateArticle() {
        Article article = createArticle();

        article.updateArticle("Did you train your dragon?", null, null);

        assertThat(article.getSlug()).isEqualTo(Slug.from("did-you-train-your-dragon?"));
        assertThat(article.getTitle()).isEqualTo("Did you train your dragon?");
        assertThat(article.getDescription()).isNotNull();
        assertThat(article.getBody()).isNotNull();
    }

    @Test
    void favorite(){
        Article article = createArticle();
        Member member2 = createMember();

        article.favorite(member2);

        assertThat(article.getFavoriteCounts()).isEqualTo(1);
        assertThatThrownBy(() -> article.favorite(member2)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void unfavorite(){
        Article article = createArticle();
        Member member2 = createMember();

        article.favorite(member2);

        article.unfavorite(member2);

        assertThat(article.getFavoriteCounts()).isEqualTo(0);
        assertThatThrownBy(() -> article.unfavorite(member2)).isInstanceOf(IllegalStateException.class);
    }
}