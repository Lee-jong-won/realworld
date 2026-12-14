package jongwon.realworld.domain.article;

import static jongwon.realworld.domain.member.MemberFixture.createMember;

import java.util.List;
import java.util.Set;
import jongwon.realworld.application.article.provided.ArticleCreateRequest;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;

public class ArticleFixture {

  public static Article createArticle(String title) {
    return createArticle(title, createMember());
  }

  public static Article createArticle(String title, Member author) {
    return new Article(
        title,
        "Ever wonder how?",
        "You have to believe",
        author,
        Set.of(new Tag("reactjs"), new Tag("angularjs"), new Tag("dragons")));
  }

  public static Article createArticle() {
    return createArticle("How to train your dragon");
  }

  public static ArticleCreateRequest createArticleCreateRequest(String title) {
    return new ArticleCreateRequest(
        title,
        "Ever wonder how?",
        "You have to believe",
        List.of("reactjs", "angularjs", "dragons"));
  }

  public static ArticleCreateRequest createArticleCreateRequest() {
    return createArticleCreateRequest("How to train your dragon");
  }
}
