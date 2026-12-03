package jongwon.realworld.domain.article;

import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static jongwon.realworld.domain.member.MemberFixture.createMember;
import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

class ArticleTest {

    @Test
    void updateArticle() {
        Member member = createMember();
        Article article = new Article(
                "How to train your dragon",
                "Ever wonder how?",
                "You have to believe",
                member,
                Set.of(new Tag("reactjs"), new Tag("angularjs"), new Tag("dragons")));

        article.updateArticle("Did you train your dragon?", null, null);

        assertThat(article.getSlug()).isEqualTo(Slug.from("did-you-train-your-dragon?"));
        assertThat(article.getTitle()).isEqualTo("Did you train your dragon?");
        assertThat(article.getDescription()).isEqualTo("Ever wonder how?");
        assertThat(article.getBody()).isEqualTo("You have to believe");
    }

    @Test
    void favorite(){
        Member member1 = createMember();
        Member member2 = createMember();

        Article article = new Article(
                "How to train your dragon",
                "Ever wonder how?",
                "You have to believe",
                member1,
                Set.of(new Tag("reactjs"), new Tag("angularjs"), new Tag("dragons")));

        article.favorite(member2);

        assertThat(article.getFavoriteCounts()).isEqualTo(1);
        assertThatThrownBy(() -> article.favorite(member2)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void unfavorite(){
        Member member1 = createMember();
        Member member2 = createMember();

        Article article = new Article(
                "How to train your dragon",
                "Ever wonder how?",
                "You have to believe",
                member1,
                Set.of(new Tag("reactjs"), new Tag("angularjs"), new Tag("dragons")));

        article.favorite(member2);

        article.unfavorite(member2);

        assertThat(article.getFavoriteCounts()).isEqualTo(0);
        assertThatThrownBy(() -> article.unfavorite(member2)).isInstanceOf(IllegalStateException.class);
    }
}