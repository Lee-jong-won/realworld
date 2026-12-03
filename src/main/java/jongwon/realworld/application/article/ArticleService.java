package jongwon.realworld.application.article;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.*;
import jongwon.realworld.application.article.required.ArticleRepository;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.article.Article;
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
    public Article write(Member author, ArticleCreateRequest request) {
        Set<Tag> tags = request.tagList().stream()
                .map(tagName -> tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(new Tag(tagName))))
                .collect(Collectors.toSet());

        Article article = new Article(
                request.title(),
                request.description(),
                request.body(),
                author,
                tags
        );

        return articleRepository.save(article);
    }

    @Override
    public Article modify(Member author,
                          String slug,
                          ArticleModifyRequest request) {
        Article article = find(slug);

        if(!article.verifyAuthor(author))
            throw new InvalidAuthorException("이 게시물을 삭제할 권한이 없습니다 Username : " + author.getUsername());

        article.updateArticle(request.title(), request.description(), request.body());

        return articleRepository.save(article);
    }

    @Override
    public void delete(Member author, String slug) {
        Article article = find(slug);

        if(!article.verifyAuthor(author))
            throw new InvalidAuthorException("이 게시물을 삭제할 권한이 없습니다 Username : " + author.getUsername());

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
}
