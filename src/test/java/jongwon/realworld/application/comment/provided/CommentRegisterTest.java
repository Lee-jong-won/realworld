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

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CommentRegisterTest {

    @Autowired
    MemberRegister memberRegister;

    @Autowired
    ArticleRegister articleRegister;

    @Autowired
    CommentRegister commentRegister;

    @Autowired
    EntityManager entityManager;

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
    void addComment(){
        CommentCreateRequest commentCreateRequest = new CommentCreateRequest("His name was my name too.");

        Comment comment = commentRegister.add(author2, article.getSlug().getValue(), commentCreateRequest);

        assertThat(comment.getArticle()).isEqualTo(article);
        assertThat(comment.getAuthor()).isEqualTo(author2);
    }

    @Test
    void delete(){
        CommentCreateRequest commentCreateRequest = new CommentCreateRequest("His name was my name too.");
        Comment comment = commentRegister.add(author2, article.getSlug().getValue(), commentCreateRequest);

        commentRegister.delete(author2, article.getSlug().getValue(), comment.getId());

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deleteFailUnauthorized(){
        CommentCreateRequest commentCreateRequest = new CommentCreateRequest("His name was my name too.");
        Comment comment = commentRegister.add(author2, article.getSlug().getValue(), commentCreateRequest);

        assertThatThrownBy(() -> commentRegister.delete(author1, article.getSlug().getValue(), comment.getId()));
    }

}