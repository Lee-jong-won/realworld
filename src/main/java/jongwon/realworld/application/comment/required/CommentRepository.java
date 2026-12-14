package jongwon.realworld.application.comment.required;

import java.util.List;
import java.util.Optional;
import jongwon.realworld.domain.comment.Comment;
import org.springframework.data.repository.Repository;

public interface CommentRepository extends Repository<Comment, Long> {
  Optional<Comment> findById(Long id);

  Comment save(Comment comment);

  void delete(Comment comment);

  List<Comment> findByArticleId(Long articleId);

  void deleteAll();
}
