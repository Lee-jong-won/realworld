package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.ArticleResponse;
import jongwon.realworld.application.article.provided.*;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ArticleApi {

    private final FollowFinder followFinder;
    private final ArticleRegister articleRegister;
    private final ArticleFinder articleFinder;
    private final ArticleFavoriteManager articleFavoriteManager;

    @GetMapping("/api/articles/{slug}")
    public ArticleResponse getArticle(@LoginMember Member loginMember,
                                      @PathVariable String slug){
        Article article = articleFinder.findBySlug("slug");
        Member author = article.getAuthor();

        boolean following = followFinder.findFollow(
                loginMember.getUsername(),
                author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);

        return ArticleResponse.of(article, favorited, following);
    }

    @PostMapping("/api/articles")
    public ArticleResponse createArticle(@LoginMember Member loginMember,
                                         @RequestBody ArticleCreateRequest articleCreateRequest){
        Article article = articleRegister.write(loginMember, articleCreateRequest);
        Member author = article.getAuthor();

        boolean following = followFinder.findFollow(loginMember.getUsername(), author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);

        return ArticleResponse.of(article, favorited, following);
    }

    @PutMapping("/api/articles/{slug}")
    public ArticleResponse updateArticle(@LoginMember Member loginMember,
                                         @PathVariable String slug,
                                         @RequestBody ArticleModifyRequest articleModifyRequest){
        Article article = articleRegister.modify(loginMember, slug, articleModifyRequest);
        Member author = article.getAuthor();

        boolean following = followFinder.findFollow(loginMember.getUsername(), author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);

        return ArticleResponse.of(article, favorited, following);
    }

    @DeleteMapping("/api/articles/{slug}")
    public ResponseEntity<Void> deleteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        articleRegister.delete(loginMember, slug);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/articles/{slug}/favorite")
    public ArticleResponse favoriteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        Article article = articleFavoriteManager.favorite(loginMember, slug);
        Member author = article.getAuthor();

        boolean following = followFinder.findFollow(loginMember.getUsername(), author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);

        return ArticleResponse.of(article, favorited, following);
    }

    @DeleteMapping("/api/articles/{slug}/favorite")
    public ArticleResponse unfavoriteArticle(@LoginMember Member loginMember, @PathVariable String slug){
        Article article = articleFavoriteManager.unfavorite(loginMember, slug);
        Member author = article.getAuthor();

        boolean following = followFinder.findFollow(loginMember.getUsername(), author.getUsername()).isPresent();
        boolean favorited = article.isFavorited(loginMember);

        return ArticleResponse.of(article, favorited, following);
    }

}
