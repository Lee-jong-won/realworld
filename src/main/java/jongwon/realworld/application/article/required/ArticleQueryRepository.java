package jongwon.realworld.application.article.required;

import jongwon.realworld.domain.article.Article;

import java.util.List;

public interface ArticleQueryRepository {

    List<Article> findFollowingArticles();

}
