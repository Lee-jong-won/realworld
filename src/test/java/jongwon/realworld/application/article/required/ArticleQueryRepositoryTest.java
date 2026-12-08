package jongwon.realworld.application.article.required;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.ArticleFixture;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberFixture;
import jongwon.realworld.domain.tag.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ArticleQueryRepositoryTest {

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    ArticleRepository articleRepository;

    @Autowired
    FollowRepository followRepository;

    @Autowired
    TagRepository tagRepository;

    @Autowired
    ArticleQueryRepository articleQueryRepository;

    Member jongwon;
    Member doori;

    @BeforeEach
    void setUp(){
        jongwon = memberRepository.save(MemberFixture.createMember("jongwon@realworld.app"));
        doori = memberRepository.save(MemberFixture.createMember("doori@realworld.app"));

        Article article = ArticleFixture.createArticle("Hello Spring", doori);
        for(Tag tag : article.getTags()){
            tagRepository.save(tag);
        }

        articleRepository.save(article);
    }

    @Test
    void findFollowingArticles(){
        followRepository.save(new Follow(jongwon, doori));

        List<Article> articles = articleQueryRepository.findFolloweeArticles(jongwon, 0, 2);

        assertThat(articles.size()).isEqualTo(1);
    }

    @Test
    void findArticles(){
        articleQueryRepository.findArticles("",
                null, null, 0, 20);
        articleQueryRepository.findArticles("angularjs", "jongwon", "doori", 0, 20);
        articleQueryRepository.findArticles(null, "jongwon", "doori", 0, 20);
    }

}