package jongwon.realworld.application.article.required;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.Slug;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface ArticleRepository extends Repository<Article, Long> {
  Article save(Article article);

  Optional<Article> findBySlug(Slug slug);

  void delete(Article article);

  void deleteAll();
}
