package jongwon.realworld.application.article.required;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.Slug;
import jongwon.realworld.domain.member.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ArticleRepository extends Repository<Article, Long> {
    Article save(Article article);
    Optional<Article> findBySlug(Slug slug);
    void delete(Article article);
}
