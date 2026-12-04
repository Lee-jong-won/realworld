package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleRegister {

    Article write(Member member, ArticleCreateRequest request);
    Article modify(Member member, String slug, ArticleModifyRequest request);
    void delete(Member member, String slug);
}
