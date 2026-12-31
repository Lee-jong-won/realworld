package jongwon.realworld.adapter.webapi;

import java.time.LocalDateTime;
import java.util.List;
import jongwon.realworld.adapter.security.authenticate.LoginMember;
import jongwon.realworld.adapter.webapi.dto.ArticleResponse;
import jongwon.realworld.adapter.webapi.dto.ArticlesResponse;
import jongwon.realworld.application.article.provided.*;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ArticleApi {

  private final ArticleRegister articleRegister;
  private final ArticleFinder articleFinder;
  private final ArticleFavoriteManager articleFavoriteManager;

  @GetMapping("/api/articles/{slug}")
  public ArticleResponse getArticle(@LoginMember Member loginMember, @PathVariable String slug) {
    return ArticleResponse.of(articleFinder.findArticleViewBySlug(slug, loginMember.getId()));
  }

  @GetMapping("/api/articles/feed")
  public ArticlesResponse feedArticles(
      @LoginMember Member loginMember,
      @RequestParam(value = "offset", defaultValue = "0") int offset,
      @RequestParam(value = "limit", defaultValue = "20") int limit) {
    List<ArticleResponse> responses =
        articleFinder.findFolloweeArticleViews(loginMember, offset, limit).stream()
            .map(ArticleResponse::of)
            .toList();
    return new ArticlesResponse(responses, responses.size());
  }

  @GetMapping("/api/articles")
  public ArticlesResponse getArticles(
          @LoginMember Member loginMember,
          @RequestParam(defaultValue = "") String tagName,
          @RequestParam(defaultValue = "") String authorName,
          @RequestParam(defaultValue = "") String favoritesName,
          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime cursorCreatedAt,
          @RequestParam(required = false) Long cursorId,
          @RequestParam(defaultValue = "20") int limit) {
    List<ArticleResponse> responses =
        articleFinder
            .findArticleViews(
                ArticleSearchCondition.of(tagName, authorName, favoritesName, cursorCreatedAt, cursorId, limit),
                loginMember.getId())
            .stream()
            .map(ArticleResponse::of)
            .toList();
    return new ArticlesResponse(responses, responses.size());
  }

  @PostMapping("/api/articles")
  public ArticleResponse createArticle(
      @LoginMember Member loginMember, @RequestBody ArticleCreateRequest articleCreateRequest) {
    Article article = articleRegister.write(loginMember, articleCreateRequest);
    return ArticleResponse.of(
        articleFinder.findArticleViewBySlug(article.getSlug().getValue(), loginMember.getId()));
  }

  @PutMapping("/api/articles/{slug}")
  public ArticleResponse updateArticle(
      @LoginMember Member loginMember,
      @PathVariable String slug,
      @RequestBody ArticleModifyRequest articleModifyRequest) {
    Article article = articleRegister.modify(loginMember, slug, articleModifyRequest);
    return ArticleResponse.of(
        articleFinder.findArticleViewBySlug(article.getSlug().getValue(), loginMember.getId()));
  }

  @DeleteMapping("/api/articles/{slug}")
  public ResponseEntity<Void> deleteArticle(
      @LoginMember Member loginMember, @PathVariable String slug) {
    articleRegister.delete(loginMember, slug);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/api/articles/{slug}/favorite")
  public ArticleResponse favoriteArticle(
      @LoginMember Member loginMember, @PathVariable String slug) {
    Article article = articleFavoriteManager.favorite(loginMember, slug);
    return ArticleResponse.of(
        articleFinder.findArticleViewBySlug(article.getSlug().getValue(), loginMember.getId()));
  }

  @DeleteMapping("/api/articles/{slug}/favorite")
  public ArticleResponse unfavoriteArticle(
      @LoginMember Member loginMember, @PathVariable String slug) {
    Article article = articleFavoriteManager.unfavorite(loginMember, slug);
    return ArticleResponse.of(
        articleFinder.findArticleViewBySlug(article.getSlug().getValue(), loginMember.getId()));
  }
}
