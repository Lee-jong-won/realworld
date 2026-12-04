package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.CommentResponse;
import jongwon.realworld.application.article.provided.ArticleFinder;
import jongwon.realworld.application.comment.provided.CommentCreateRequest;
import jongwon.realworld.application.comment.provided.CommentFinder;
import jongwon.realworld.application.comment.provided.CommentRegister;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.comment.Comment;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentApi {

    private final CommentRegister commentRegister;
    private final CommentFinder commentFinder;
    private final ArticleFinder articleFinder;
    private final FollowFinder followFinder;

    @PostMapping("/api/articles/{slug}/comments")
    public CommentResponse addCommentsToArticle(
            @LoginMember Member loginMember,
            @RequestBody CommentCreateRequest commentCreateRequest,
            @PathVariable String slug){

        Comment comment = commentRegister.add(loginMember, slug, commentCreateRequest);
        boolean following = followFinder.
                findFollow(loginMember.getUsername(), comment.getAuthor().getUsername()).isPresent();

        return CommentResponse.of(comment, following);
    }

    @GetMapping("/api/articles/{slug}/comments")
    public List<CommentResponse> getCommentsFromAnArticle(
            @LoginMember Member loginMember,
            @PathVariable String slug
    ){
        Article article = articleFinder.findBySlug(slug);
        List<Comment> comments = commentFinder.findByArticle(article.getId());

        List<CommentResponse> commentResponses = new ArrayList<>();
        for(Comment comment : comments){
            boolean following = followFinder.findFollow(loginMember.getUsername(), comment.getAuthor().getUsername()).isPresent();
            CommentResponse commentResponse = CommentResponse.of(comment, following);
            commentResponses.add(commentResponse);
        }

        return commentResponses;
    }

    @DeleteMapping("/api/articles/{slug}/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @LoginMember Member loginMember,
            @PathVariable String slug,
            @PathVariable Long id){
        commentRegister.delete(loginMember, slug, id);

        return ResponseEntity.noContent().build();
    }
}
