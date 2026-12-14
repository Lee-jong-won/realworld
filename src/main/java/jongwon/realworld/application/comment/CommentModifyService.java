package jongwon.realworld.application.comment;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.article.provided.ArticleFinder;
import jongwon.realworld.application.comment.provided.CommentCreateRequest;
import jongwon.realworld.application.comment.provided.CommentFinder;
import jongwon.realworld.application.comment.provided.CommentRegister;
import jongwon.realworld.application.comment.required.CommentRepository;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Transactional
@RequiredArgsConstructor
@Validated
public class CommentModifyService implements CommentRegister {

  private final CommentRepository commentRepository;
  private final ArticleFinder articleFinder;
  private final CommentFinder commentFinder;

  @Override
  public Comment add(Member member, String slug, CommentCreateRequest commentCreateRequest) {
    Article article = articleFinder.findBySlug(slug);
    Comment comment = new Comment(commentCreateRequest.body(), article, member);

    return commentRepository.save(comment);
  }

  @Override
  public void delete(Member member, String slug, Long commentId) {
    Article article = articleFinder.findBySlug(slug);
    Comment comment = commentFinder.find(commentId);

    comment.ensureArticle(article);
    comment.ensureAuthor(member);

    commentRepository.delete(comment);
  }
}
