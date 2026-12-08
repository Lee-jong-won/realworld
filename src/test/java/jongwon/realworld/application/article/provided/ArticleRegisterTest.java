package jongwon.realworld.application.article.provided;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.InvalidAuthorException;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.ArticleFixture;
import jongwon.realworld.domain.article.DuplicateSlugException;
import jongwon.realworld.domain.article.Slug;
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
class ArticleRegisterTest {

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    ArticleRegister articleRegister;

    @Autowired
    EntityManager entityManager;

    Member author1;
    Member author2;
    @Autowired
    private ArticleFinder articleFinder;

    @BeforeEach
    void setUp(){
        author1 = memberRegister.register(createMemberRegisterRequest("jongwon", "jongwon@realworld.app"));
        author2 = memberRegister.register(createMemberRegisterRequest("doori", "doori@realworld.app"));
    }


    @Test
    void write() {
        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");

        Article article = articleRegister.write(author1, articleCreateRequest);

        assertThat(article.getId()).isNotNull();
    }

    @Test
    void writeFailDuplicateSlug(){
        ArticleCreateRequest articleCreateRequest1 = ArticleFixture.createArticleCreateRequest("How to train dragon");
        articleRegister.write(author1, articleCreateRequest1);

        ArticleCreateRequest articleCreateRequest2 = ArticleFixture.createArticleCreateRequest("How to train dragon");

        assertThatThrownBy(() -> articleRegister.write(author2, articleCreateRequest2))
                .isInstanceOf(DuplicateSlugException.class);
    }

    @Test
    void modify(){
        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");
        Article article = articleRegister.write(author1, articleCreateRequest);

        entityManager.flush();
        entityManager.clear();

        ArticleModifyRequest articleModifyRequest = new ArticleModifyRequest("How to train jongwon", null, null);
        article = articleRegister.modify(author1,
                article.getSlug().getValue(),
                articleModifyRequest);

        entityManager.flush();
        entityManager.clear();

        assertThat(article.getSlug()).isEqualTo(Slug.from(articleModifyRequest.title()));
        assertThat(article.getTitle()).isEqualTo(articleModifyRequest.title());
        assertThat(article.getBody()).isEqualTo(articleCreateRequest.body());
        assertThat(article.getDescription()).isEqualTo(articleCreateRequest.description());
    }

    @Test
    void modifyFailInvalidAuthor(){
        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");
        Article article = articleRegister.write(author1, articleCreateRequest);

        entityManager.flush();
        entityManager.clear();

        ArticleModifyRequest articleModifyRequest = new ArticleModifyRequest("How to train jongwon", null, null);

        assertThatThrownBy(() -> articleRegister.modify(author2, article.getSlug().getValue(), articleModifyRequest))
                .isInstanceOf(InvalidAuthorException.class);
    }

    @Test
    void modifyFailAlreadyExistSlug(){
        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");
        Article article1 = articleRegister.write(author1, articleCreateRequest);

        ArticleCreateRequest articleCreateRequest2 = ArticleFixture.createArticleCreateRequest("How to train jongwon");
        Article article2 = articleRegister.write(author2, articleCreateRequest2);

        ArticleModifyRequest articleModifyRequest = new ArticleModifyRequest("How to train jongwon", null, null);

        assertThatThrownBy(() -> articleRegister.modify(author1, article1.getSlug().getValue(), articleModifyRequest))
                .isInstanceOf(DuplicateSlugException.class);
    }

    @Test
    void delete(){
        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");
        Article article = articleRegister.write(author1, articleCreateRequest);

        entityManager.flush();
        entityManager.clear();

        articleRegister.delete(author1, article.getSlug().getValue());

        entityManager.flush();
        entityManager.clear();
    }

}