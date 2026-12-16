package jongwon.realworld.support;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.ArticleCreateRequest;
import jongwon.realworld.application.article.provided.ArticleFavoriteManager;
import jongwon.realworld.application.article.provided.ArticleFinder;
import jongwon.realworld.application.article.provided.ArticleRegister;
import jongwon.realworld.application.comment.provided.CommentCreateRequest;
import jongwon.realworld.application.comment.provided.CommentFinder;
import jongwon.realworld.application.comment.provided.CommentRegister;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.application.follow.provided.FollowRegister;
import jongwon.realworld.application.member.provided.LoginResult;
import jongwon.realworld.application.member.provided.MemberAuthenticator;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.application.member.provided.MemberRegister;
import jongwon.realworld.application.tag.provided.TagFinder;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.MemberLoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static jongwon.realworld.domain.member.MemberFixture.createMemberRegisterRequest;
import static org.springframework.util.Assert.state;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public abstract class IntegrationTest {

  protected static final String AUTHORIZATION = "Authorization";
  protected static final String HEADER_PREFIX = "Token ";

  @Autowired protected ObjectMapper objectMapper;
  @Autowired protected MockMvcTester mvcTester;
  @Autowired protected EntityManager entityManager;

  @Autowired protected MemberRegister memberRegister;
  @Autowired protected MemberFinder memberFinder;
  @Autowired protected MemberAuthenticator memberAuthenticator;

  @Autowired protected ArticleRegister articleRegister;
  @Autowired protected ArticleFavoriteManager articleFavoriteManager;
  @Autowired protected ArticleFinder articleFinder;

  @Autowired protected FollowRegister followRegister;
  @Autowired protected FollowFinder followFinder;

  @Autowired protected CommentRegister commentRegister;
  @Autowired protected CommentFinder commentFinder;

  @Autowired protected TagFinder tagFinder;

  protected String token;
  protected Member member;

  protected Member otherMember;

  protected void prepareMemberRegister() {
    member =
        memberRegister.register(createMemberRegisterRequest("jongwon", "jongwon@hwapyeong.com"));
  }

  protected void prepareOtherMemberRegister() {
    otherMember =
        memberRegister.register(createMemberRegisterRequest("doori", "doori@hwapyeong.com"));
  }

  protected void prepareLogin() {
    state(member != null, "멤버를 준비해주세요.");

    LoginResult loginResult =
        memberAuthenticator.login(new MemberLoginRequest("jongwon@hwapyeong.com", "hwapyeong"));

    token = loginResult.token();
  }

  protected void prepareFollowing() {
    state(member != null, "멤버를 준비해주세요.");
    state(otherMember != null, "다른 멤버를 준비해주세요.");

    followRegister.follow(member.getUsername(), otherMember.getUsername());
  }

  protected void prepareArticles() {
    state(member != null, "멤버를 준비해주세요.");
    state(otherMember != null, "다른 멤버를 준비해주세요.");

    articleRegister.write(
        member,
        new ArticleCreateRequest(
            "Hello Spring",
            "description",
            "article body",
            List.of("AngularJs", "reactJs", "nodeJs")));
    commentRegister.add(otherMember, "hello-spring", new CommentCreateRequest("GOOD"));
    commentRegister.add(otherMember, "hello-spring", new CommentCreateRequest("GOOD2"));

    articleFavoriteManager.favorite(member, "hello-spring");
    articleFavoriteManager.favorite(otherMember, "hello-spring");

    articleRegister.write(
        otherMember,
        new ArticleCreateRequest(
            "Hello Spring2", "description", "article body", List.of("spring", "reactJs")));

    articleRegister.write(
        otherMember,
        new ArticleCreateRequest(
            "Hello Spring3", "description", "article body", List.of("spring", "aop", "jpa")));
  }
}
