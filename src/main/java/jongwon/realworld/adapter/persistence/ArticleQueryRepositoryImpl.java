package jongwon.realworld.adapter.persistence;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import jongwon.realworld.application.article.provided.ArticleSearchCondition;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.QArticle;
import jongwon.realworld.domain.follow.QFollow;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.QMember;
import jongwon.realworld.domain.tag.QTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ArticleQueryRepositoryImpl implements ArticleQueryRepository {

  private final JPAQueryFactory jpaQueryFactory;

  @Override
  public List<ArticleView> findArticleViews(
      ArticleSearchCondition articleSearchCondition, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var following = isFollowing(author, viewerId);

    QTag filterTag = new QTag("filterTag");
    QMember favoritingMember = new QMember("favoritingMember");

    boolean hasTagName = !isEmpty(articleSearchCondition.tagName());
    boolean hasFavoritesName = !isEmpty(articleSearchCondition.favoritesName());
    boolean hasAuthorName = !isEmpty(articleSearchCondition.authorName());

    var query =
        jpaQueryFactory
            .select(
                article.id,
                article.slug.value,
                article.title,
                article.description,
                article.body,
                article.createdAt,
                article.modifiedAt,
                author.username,
                author.bio,
                author.image.url,
                favoritesCount,
                favorited,
                following)
            .from(article)
            .join(article.author, author);

    if (hasTagName) {
      query.join(article.tags, filterTag);
    }

    if (hasFavoritesName) {
      query.join(article.favorites, favoritingMember);

      // username이 같은 여러 회원의 좋아요로 인한 중복 제거
      query.distinct();
    }

    // 검색 필터
    query.where(
        hasTagName ? filterTag.name.eq(articleSearchCondition.tagName()) : null,
        hasFavoritesName
            ? favoritingMember.username.eq(articleSearchCondition.favoritesName())
            : null,
        hasAuthorName ? author.username.eq(articleSearchCondition.authorName()) : null);

    // 커서가 있는 경우 다음 페이지 조건 추가
    var cursor = articleSearchCondition.cursor();

    if (cursor != null) {
      query.where(
              article.createdAt.lt(cursor.createdAt())
                      .or(
                              article.createdAt.eq(cursor.createdAt())
                                      .and(article.id.lt(cursor.id()))
                      )
      );
    }

    // 정렬 및 페이징
    List<Tuple> rows =
            query
                    .orderBy(article.createdAt.desc(), article.id.desc())
                    .limit(articleSearchCondition.limit())
                    .fetch();

    if (rows.isEmpty()) {
      return List.of();
    }

    List<Long> articleIds = rows.stream().map(row -> row.get(article.id)).toList();

    Map<Long, List<String>> tagsByArticleId = findTagsByArticleIds(articleIds);

    return rows.stream()
            .map(row -> toArticleView(
                    row,
                    article,
                    author,
                    tagsByArticleId.getOrDefault(row.get(article.id), List.of()),
                    favoritesCount,
                    favorited,
                    Boolean.TRUE.equals(row.get(following))))
            .toList();
  }

  @Override
  public Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QTag tag = new QTag("tag");

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var following = isFollowing(author, viewerId);

    List<Tuple> rows =
        jpaQueryFactory
            .select(
                article.slug.value,
                article.title,
                article.description,
                article.body,
                article.createdAt,
                article.modifiedAt,
                author.username,
                author.bio,
                author.image.url,
                favoritesCount,
                favorited,
                following,
                tag.name)
            .from(article)
            .join(article.author, author)
            .leftJoin(article.tags, tag)
            .where(article.slug.value.eq(slug))
            .orderBy(tag.name.asc())
            .fetch();

    if (rows.isEmpty()) {
      return Optional.empty();
    }

    List<String> tags =
        rows.stream().map(row -> row.get(tag.name)).filter(Objects::nonNull).distinct().toList();

    Tuple first = rows.getFirst();

    return Optional.of(
            toArticleView(
                    first,
                    article,
                    author,
                    tags,
                    favoritesCount,
                    favorited,
                    Boolean.TRUE.equals(first.get(following))));
  }

  @Override
  public List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    Long viewerId = follower.getId();

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var followsAuthor = isFollowing(author, viewerId);

    // 태그 조인 없이 게시글 단위로 페이징
    List<Tuple> rows =
        jpaQueryFactory
            .select(
                article.id,
                article.slug.value,
                article.title,
                article.description,
                article.body,
                article.createdAt,
                article.modifiedAt,
                author.username,
                author.bio,
                author.image.url,
                favoritesCount,
                favorited)
            .from(article)
            .join(article.author, author)
            .where(followsAuthor)
            .orderBy(article.createdAt.desc())
            .offset(offset)
            .limit(limit)
            .fetch();

    if (rows.isEmpty()) {
      return List.of();
    }

    Map<Long, List<String>> tagsByArticleId = findTagsByArticleIds(
            rows.stream().map(row -> row.get(article.id)).toList());

    // 첫 번째 쿼리의 게시글 정렬 순서 유지
    return rows.stream()
        .map(
            row -> toArticleView(
                    row,
                    article,
                    author,
                    tagsByArticleId.getOrDefault(row.get(article.id), List.of()),
                    favoritesCount,
                    favorited,
                    true
            ))
        .toList();
  }

  private boolean isEmpty(String condition) {
    return condition == null || condition.isBlank();
  }

  private Expression<Long> favoritesCount(QArticle article) {
    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");

    return JPAExpressions
            .select(favoriteMember.id.count())
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id));
  }

  private BooleanExpression isFavorited(QArticle article, Long viewerId) {
    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");

    return JPAExpressions
            .selectOne()
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(
                    favoriteArticle.id.eq(article.id),
                    favoriteMember.id.eq(viewerId))
            .exists();
  }

  private BooleanExpression isFollowing(QMember author, Long viewerId) {
    QFollow follow = new QFollow("viewerFollow");

    return JPAExpressions
            .selectOne()
            .from(follow)
            .where(
                    follow.follower.id.eq(viewerId),
                    follow.followee.id.eq(author.id))
            .exists();
  }

  private Map<Long, List<String>> findTagsByArticleIds(List<Long> articleIds) {
    if (articleIds.isEmpty()) {
      return Map.of();
    }

    QArticle article = QArticle.article;
    QTag tag = new QTag("resultTag");

    List<Tuple> tagRows = jpaQueryFactory
            .select(article.id, tag.name)
            .from(article)
            .join(article.tags, tag)
            .where(article.id.in(articleIds))
            .orderBy(tag.name.asc())
            .fetch();

    return tagRows.stream()
            .collect(
                    Collectors.groupingBy(
                            row -> row.get(article.id),
                            Collectors.mapping(
                                    row -> row.get(tag.name),
                                    Collectors.toList())));
  }

  private ArticleView toArticleView(
          Tuple row,
          QArticle article,
          QMember author,
          List<String> tags,
          Expression<Long> favoritesCount,
          Expression<Boolean> favorited,
          boolean following) {

    return new ArticleView(
            row.get(article.slug.value),
            row.get(article.title),
            row.get(article.description),
            row.get(article.body),
            tags,
            row.get(article.createdAt),
            row.get(article.modifiedAt),
            Boolean.TRUE.equals(row.get(favorited)),
            Objects.requireNonNull(row.get(favoritesCount)),
            row.get(author.username),
            row.get(author.bio),
            row.get(author.image.url),
            following);
  }
}
