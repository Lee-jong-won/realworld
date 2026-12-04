package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

import java.util.List;

public interface ArticleFinder {

    Article findBySlug(String slug);
    List<Article> findFolloweeArticles(Member follower, int offset, int limit);

}
