package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleFavoriteManager {
    Article favorite(Member member, String slug);
    Article unfavorite(Member member, String slug);
}

