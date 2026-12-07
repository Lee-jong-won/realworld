package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.ArticleResponse;
import jongwon.realworld.adapter.webapi.dto.ArticlesResponse;
import jongwon.realworld.application.article.provided.*;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ArticleApi {
    // OSIV

    private final FollowFinder followFinder;
    private final ArticleRegister articleRegister;
    private final ArticleFinder articleFinder;
    private final ArticleFavoriteManager articleFavoriteManager;

    @GetMapping("/api/articles/{slug}")
    public ArticleResponse getArticle(@LoginMember Member loginMember,
                                      @PathVariable String slug){
        Article article = articleFinder.findBySlug(slug);
        return createArticleResponse(loginMember, article);
    }

    @GetMapping("/api/articles/feed")
    public ArticlesResponse feedArticles(@LoginMember Member loginMember,
                                              @RequestParam(value = "offset", defaultValue = "0") int offset,
                                              @RequestParam(value = "limit", defaultValue = "20") int limit){
        List<Article> articles = articleFinder.findFolloweeArticles(loginMember, offset, limit);
        return createArticlesResponse(loginMember, articles);
    }

    @GetMapping("/api/articles")
    public ArticlesResponse getArticles(@LoginMember Member loginMember,
                                              @RequestParam(defaultValue = "") String tagName,
                                              @RequestParam(defaultValue = "") String authorName,
                                              @RequestParam(defaultValue = "") String favoritesName,
                                              @RequestParam(defaultValue = "0") int offset,
                                              @RequestParam(defaultValue = "20") int limit){
        List<Article> articles = articleFinder.findArticles(tagName, authorName, favoritesName, offset, limit);
        return createArticlesResponse(loginMember, articles);
    }

    @PostMapping("/api/articles")
    public ArticleResponse createArticle(@LoginMember Member loginMember,
                                         @RequestBody ArticleCreateRequest articleCreateRequest){
        Article article = articleRegister.write(loginMember, articleCreateRequest);
        return createArticleResponse(loginMember, article);
    }

    @PutMapping("/api/articles/{slug}")
    public ArticleResponse updateArticle(@LoginMember Member loginMember,
                                         @PathVariable String slug,
                                         @RequestBody ArticleModifyRequest articleModifyRequest){
        Article article = articleRegister.modify(loginMember, slug, articleModifyRequest);
        return createArticleResponse(loginMember, article);
    }

    @DeleteMapping("/api/articles/{slug}")
    public ResponseEntity<Void> deleteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        articleRegister.delete(loginMember, slug);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/articles/{slug}/favorite")
    public ArticleResponse favoriteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        Article article = articleFavoriteManager.favorite(loginMember, slug);
        return createArticleResponse(loginMember, article);
    }

    @DeleteMapping("/api/articles/{slug}/favorite")
    public ArticleResponse unfavoriteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        Article article = articleFavoriteManager.unfavorite(loginMember, slug);
        return createArticleResponse(loginMember, article);
    }

    private ArticlesResponse createArticlesResponse(Member loginMember, List<Article> articles){
        List<ArticleResponse> articleResponses = new ArrayList<>();
        for(Article article : articles){
            articleResponses.add(createArticleResponse(loginMember, article));
        }
        return new ArticlesResponse(articleResponses, articleResponses.size());
    }

    private ArticleResponse createArticleResponse(Member loginMember, Article article){
        Member author = article.getAuthor();
        boolean following = followFinder.findFollow(loginMember.getUsername(), author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);
        return ArticleResponse.of(article, favorited, following);
    }

}
