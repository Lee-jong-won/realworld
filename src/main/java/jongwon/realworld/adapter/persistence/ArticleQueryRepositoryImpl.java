package jongwon.realworld.adapter.persistence;

import com.querydsl.core.Tuple;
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

    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");
    QFollow follow = new QFollow("viewerFollow");

    var favoritesCount =
        JPAExpressions.select(favoriteMember.id.count())
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id));

    var favorited =
        JPAExpressions.selectOne()
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id), favoriteMember.id.eq(viewerId))
            .exists();

    var following =
        JPAExpressions.selectOne()
            .from(follow)
            .where(follow.follower.id.eq(viewerId), follow.followee.id.eq(author.id))
            .exists();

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

    // 검색 조건이 있을 때만 INNER JOIN 추가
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

    // 게시글 단위로 정렬 및 페이징
    List<Tuple> rows =
        query
            .orderBy(article.createdAt.desc(), article.id.desc())
            .offset(articleSearchCondition.offset())
            .limit(articleSearchCondition.limit())
            .fetch();

    if (rows.isEmpty()) {
      return List.of();
    }

    List<Long> articleIds = rows.stream().map(row -> row.get(article.id)).toList();

    // 2. 현재 페이지 게시글의 전체 태그 조회
    QTag tag = new QTag("resultTag");

    List<Tuple> tagRows =
        jpaQueryFactory
            .select(article.id, tag.name)
            .from(article)
            .join(article.tags, tag)
            .where(article.id.in(articleIds))
            .orderBy(tag.name.asc())
            .fetch();

    Map<Long, List<String>> tagsByArticleId =
        tagRows.stream()
            .collect(
                Collectors.groupingBy(
                    row -> row.get(article.id),
                    Collectors.mapping(row -> row.get(tag.name), Collectors.toList())));

    return rows.stream()
        .map(
            row ->
                new ArticleView(
                    row.get(article.slug.value),
                    row.get(article.title),
                    row.get(article.description),
                    row.get(article.body),
                    tagsByArticleId.getOrDefault(row.get(article.id), List.of()),
                    row.get(article.createdAt),
                    row.get(article.modifiedAt),
                    Boolean.TRUE.equals(row.get(favorited)),
                    Objects.requireNonNull(row.get(favoritesCount)),
                    row.get(author.username),
                    row.get(author.bio),
                    row.get(author.image.url),
                    Boolean.TRUE.equals(row.get(following))))
        .toList();
  }

  @Override
  public Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QTag tag = new QTag("tag");

    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");
    QFollow follow = new QFollow("viewerFollow");

    var favoritesCount =
        JPAExpressions.select(favoriteMember.id.count())
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id));

    var favorited =
        JPAExpressions.selectOne()
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id), favoriteMember.id.eq(viewerId))
            .exists();

    var following =
        JPAExpressions.selectOne()
            .from(follow)
            .where(follow.follower.id.eq(viewerId), follow.followee.id.eq(author.id))
            .exists();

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
        new ArticleView(
            first.get(article.slug.value),
            first.get(article.title),
            first.get(article.description),
            first.get(article.body),
            tags,
            first.get(article.createdAt),
            first.get(article.modifiedAt),
            first.get(favorited),
            first.get(favoritesCount),
            first.get(author.username),
            first.get(author.bio),
            first.get(author.image.url),
            first.get(following)));
  }

  @Override
  public List<ArticleView> findFolloweeArticleViews(Member follower, int offset, int limit) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QFollow follow = new QFollow("feedFollow");

    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");

    Long viewerId = follower.getId();

    var followsAuthor =
        JPAExpressions.selectOne()
            .from(follow)
            .where(follow.follower.id.eq(viewerId), follow.followee.id.eq(author.id))
            .exists();

    var favoritesCount =
        JPAExpressions.select(favoriteMember.id.count())
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id));

    var favorited =
        JPAExpressions.selectOne()
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id), favoriteMember.id.eq(viewerId))
            .exists();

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

    List<Long> articleIds = rows.stream().map(row -> row.get(article.id)).toList();

    // 현재 페이지에 포함된 게시글의 태그만 일괄 조회
    QTag tag = new QTag("feedTag");

    List<Tuple> tagRows =
        jpaQueryFactory
            .select(article.id, tag.name)
            .from(article)
            .join(article.tags, tag)
            .where(article.id.in(articleIds))
            .orderBy(tag.name.asc())
            .fetch();

    Map<Long, List<String>> tagsByArticleId =
        tagRows.stream()
            .collect(
                Collectors.groupingBy(
                    row -> row.get(article.id),
                    Collectors.mapping(row -> row.get(tag.name), Collectors.toList())));

    // 첫 번째 쿼리의 게시글 정렬 순서 유지
    return rows.stream()
        .map(
            row ->
                new ArticleView(
                    row.get(article.slug.value),
                    row.get(article.title),
                    row.get(article.description),
                    row.get(article.body),
                    tagsByArticleId.getOrDefault(row.get(article.id), List.of()),
                    row.get(article.createdAt),
                    row.get(article.modifiedAt),
                    Boolean.TRUE.equals(row.get(favorited)),
                    Objects.requireNonNull(row.get(favoritesCount)),
                    row.get(author.username),
                    row.get(author.bio),
                    row.get(author.image.url),
                    true))
        .toList();
  }

  private BooleanExpression tagNameEq(String tagName) {
    if (isEmpty(tagName)) return null;

    QArticle tagArticle = new QArticle("tagArticle");
    QTag filterTag = new QTag("filterTag");

    return JPAExpressions.selectOne()
        .from(tagArticle)
        .join(tagArticle.tags, filterTag)
        .where(tagArticle.id.eq(QArticle.article.id), filterTag.name.eq(tagName))
        .exists();
  }

  private BooleanExpression favoritesNameEq(String favoriteName) {
    if (isEmpty(favoriteName)) return null;

    QArticle likedArticle = new QArticle("likedArticle");
    QMember likedMember = new QMember("likedMember");

    return JPAExpressions.selectOne()
        .from(likedArticle)
        .join(likedArticle.favorites, likedMember)
        .where(likedArticle.id.eq(QArticle.article.id), likedMember.username.eq(favoriteName))
        .exists();
  }

  private BooleanExpression authorNameEq(String authorName) {
    if (isEmpty(authorName)) return null;
    return QArticle.article.author.username.eq(authorName);
  }

  private boolean isEmpty(String condition) {
    return condition == null || condition.isBlank();
  }
}
