package jongwon.realworld.application.comment.provided;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.ArticleCreateRequest;
import jongwon.realworld.application.article.provided.ArticleRegister;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.ArticleFixture;
import jongwon.realworld.domain.comment.Comment;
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
class CommentFinderTest {

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    ArticleRegister articleRegister;

    @Autowired
    CommentRegister commentRegister;

    @Autowired
    EntityManager entityManager;

    @Autowired
    private CommentFinder commentFinder;

    Member author1;
    Member author2;
    Article article;

    @BeforeEach
    void setUp(){
        author1 = memberRegister.register(createMemberRegisterRequest("jongwon", "jongwon@realworld.app"));
        author2 = memberRegister.register(createMemberRegisterRequest("doori", "doori@realworld.app"));

        ArticleCreateRequest articleCreateRequest = ArticleFixture.createArticleCreateRequest("How to train dragon");
        article = articleRegister.write(author1, articleCreateRequest);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByArticle(){
        CommentCreateRequest commentCreateRequest1 = new CommentCreateRequest("His name was my name too.");
        commentRegister.add(author2, article.getSlug().getValue(), commentCreateRequest1);

        CommentCreateRequest commentCreateRequest2 = new CommentCreateRequest("His name was my name");
        commentRegister.add(author2, article.getSlug().getValue(), commentCreateRequest2);

        entityManager.flush();
        entityManager.clear();

        List<Comment> comments = commentFinder.findByArticle(article.getId());

        assertThat(comments.size()).isEqualTo(2);
    }
}