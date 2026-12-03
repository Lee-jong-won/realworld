package jongwon.realworld.application.article.provided;

import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleRegister {

    Article write(Member author, ArticleCreateRequest request);
    Article modify(Member author, String slug, ArticleModifyRequest request);
    void delete(Member author, String slug);
}
