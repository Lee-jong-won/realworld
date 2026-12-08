package jongwon.realworld.application.article.provided;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.follow.provided.FollowRegister;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.ArticleFixture;
import jongwon.realworld.domain.member.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ArticleFinderTest {

    @Autowired
    ArticleFinder articleFinder;

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    ArticleRegister articleRegister;

    @Autowired
    FollowRegister followRegister;

    Member author1;
    Member author2;

    @BeforeEach
    void setUp(){
        author1 = memberRegister.register(createMemberRegisterRequest("jongwon", "jongwon@realworld.app"));
        author2 = memberRegister.register(createMemberRegisterRequest("doori", "doori@realworld.app"));
        followRegister.follow(author1.getUsername(), author2.getUsername());
    }

    @Test
    void findFolloweeArticles(){
        ArticleCreateRequest articleCreateRequest1 = ArticleFixture.createArticleCreateRequest("How to train dragon");
        articleRegister.write(author2, articleCreateRequest1);

        ArticleCreateRequest articleCreateRequest2 = ArticleFixture.createArticleCreateRequest("How to train dragon2");
        articleRegister.write(author2, articleCreateRequest2);

        ArticleCreateRequest articleCreateRequest3 = ArticleFixture.createArticleCreateRequest("How to train dragon3");
        articleRegister.write(author2, articleCreateRequest3);
        
        List<Article> articles = articleFinder.findFolloweeArticles(author1, 0, 3);
        
        assertThat(articles.size()).isEqualTo(3);
    }

    @Test
    void findArticles(){


    }

}