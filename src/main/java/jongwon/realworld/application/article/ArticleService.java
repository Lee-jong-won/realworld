package jongwon.realworld.application.article;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.*;
import jongwon.realworld.application.article.required.ArticleRepository;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.DuplicateSlugException;
import jongwon.realworld.domain.article.Slug;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService implements ArticleRegister, ArticleFavoriteManager {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;

    @Override
    public Article write(Member member, ArticleCreateRequest request) {
        checkDuplicateSlug(Slug.from(request.title()));

        Set<Tag> tags = request.tagList().stream()
                .map(tagName -> tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(new Tag(tagName))))
                .collect(Collectors.toSet());

        Article article = new Article(
                request.title(),
                request.description(),
                request.body(),
                member,
                tags
        );

        return articleRepository.save(article);
    }

    @Override
    public Article modify(Member member,
                          String slug,
                          ArticleModifyRequest request) {
        Article article = find(slug);

        checkDuplicateSlug(Slug.from(request.title()));
        checkAuthorization(article, member);

        article.updateArticle(request.title(), request.description(), request.body());

        return articleRepository.save(article);
    }

    @Override
    public void delete(Member member, String slug) {
        Article article = find(slug);

        if(!article.verifyAuthor(member))
            throw new InvalidAuthorException("이 게시물을 삭제할 권한이 없습니다 Username : " + member.getUsername());

        articleRepository.delete(article);
    }

    @Override
    public Article favorite(Member member, String slug) {
        Article article = find(slug);
        article.favorite(member);
        return articleRepository.save(article);
    }

    @Override
    public Article unfavorite(Member member, String slug) {
        Article article = find(slug);
        article.unfavorite(member);
        return articleRepository.save(article);
    }

    private Article find(String slug){
        return articleRepository.findBySlug(new Slug(slug))
                .orElseThrow( () -> new IllegalArgumentException("Article을 찾을 수 없습니다 Slug : " + slug));
    }

    private void checkDuplicateSlug(Slug slug) {
        if(articleRepository.findBySlug(slug).isPresent()){
            throw new DuplicateSlugException("이미 사용중인 Slug 입니다: " + slug.value());
        }
    }

    private void checkAuthorization(Article article, Member target){
        if(!article.verifyAuthor(target))
            throw new InvalidAuthorException("이 게시물을 삭제할 권한이 없습니다 Username : " + target.getUsername());
    }
}
