package jongwon.realworld.application.comment.provided;

import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.domain.member.Member;

public interface CommentRegister {
    Comment add(Member member, String slug, CommentCreateRequest commentCreateRequest);
    void delete(Member member, String slug, Long commentId);
}
