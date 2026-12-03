package jongwon.realworld.domain.article;

import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.tag.Tag;

import java.util.Set;

import static jongwon.realworld.domain.member.MemberFixture.createMember;

public class ArticleFixture {

    public static Article createArticle(String title){
        return new Article(title, "Ever wonder how?", "You have to believe",  createMember(),
                Set.of(new Tag("reactjs"), new Tag("angularjs"), new Tag("dragons")));
    }

    public static Article createArticle(){
        return createArticle("How to train your dragon");
    }

}
