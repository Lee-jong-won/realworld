package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;

public interface ArticleFinder {

    Article findBySlug(String slug);

}
