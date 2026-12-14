package jongwon.realworld.application.article.provided;

import jakarta.validation.Valid;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.member.Member;

public interface ArticleRegister {
  Article write(Member member, @Valid ArticleCreateRequest request);

  Article modify(Member member, String slug, @Valid ArticleModifyRequest request);

  void delete(Member member, String slug);
}
