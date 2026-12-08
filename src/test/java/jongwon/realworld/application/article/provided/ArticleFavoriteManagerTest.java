package jongwon.realworld.application.article.provided;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.ArticleFixture;
import jongwon.realworld.domain.member.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ArticleFavoriteManagerTest {

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    ArticleFavoriteManager articleFavoriteManager;

    @Autowired
    ArticleRegister articleRegister;

    @Autowired
    EntityManager entityManager;

    Member author1;
    Member author2;
    Article article;

    @BeforeEach
    void setUp(){
        author1 = memberRegister.register(createMemberRegisterRequest("jongwon", "jongwon@realworld.app"));
        author2 = memberRegister.register(createMemberRegisterRequest("doori", "doori@realworld.app"));

        ArticleCreateRequest articleCreateRequest1 = ArticleFixture.createArticleCreateRequest("How to train dragon");
        article = articleRegister.write(author1, articleCreateRequest1);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void favorite(){
        article = articleFavoriteManager.favorite(author2, article.getSlug().getValue());
        article = articleFavoriteManager.favorite(author1, article.getSlug().getValue());

        assertThat(article.getFavoriteCounts()).isEqualTo(2);
    }

    @Test
    void favoriteFailAlreadyFavorited(){
        article = articleFavoriteManager.favorite(author2, article.getSlug().getValue());

        assertThatThrownBy(() -> articleFavoriteManager.favorite(author2, article.getSlug().getValue())).
                isInstanceOf(IllegalStateException.class);
    }

    @Test
    void unfavorite(){
        article = articleFavoriteManager.favorite(author2, article.getSlug().getValue());
        article = articleFavoriteManager.favorite(author1, article.getSlug().getValue());

        assertThat(article.getFavoriteCounts()).isEqualTo(2);

        article = articleFavoriteManager.unfavorite(author1, article.getSlug().getValue());

        assertThat(article.getFavoriteCounts()).isEqualTo(1);
    }

}