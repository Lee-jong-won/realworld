package jongwon.realworld.domain.article;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QArticle is a Querydsl query type for Article
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QArticle extends EntityPathBase<Article> {

    private static final long serialVersionUID = 1941421636L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QArticle article = new QArticle("article");

    public final jongwon.realworld.domain.QAbstractEntity _super = new jongwon.realworld.domain.QAbstractEntity(this);

    public final jongwon.realworld.domain.member.QMember author;

    public final StringPath body = createString("body");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath description = createString("description");

    public final SetPath<jongwon.realworld.domain.member.Member, jongwon.realworld.domain.member.QMember> favorites = this.<jongwon.realworld.domain.member.Member, jongwon.realworld.domain.member.QMember>createSet("favorites", jongwon.realworld.domain.member.Member.class, jongwon.realworld.domain.member.QMember.class, PathInits.DIRECT2);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> modifiedAt = createDateTime("modifiedAt", java.time.LocalDateTime.class);

    public final QSlug slug;

    public final SetPath<jongwon.realworld.domain.tag.Tag, jongwon.realworld.domain.tag.QTag> tags = this.<jongwon.realworld.domain.tag.Tag, jongwon.realworld.domain.tag.QTag>createSet("tags", jongwon.realworld.domain.tag.Tag.class, jongwon.realworld.domain.tag.QTag.class, PathInits.DIRECT2);

    public final StringPath title = createString("title");

    public QArticle(String variable) {
        this(Article.class, forVariable(variable), INITS);
    }

    public QArticle(Path<? extends Article> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QArticle(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QArticle(PathMetadata metadata, PathInits inits) {
        this(Article.class, metadata, inits);
    }

    public QArticle(Class<? extends Article> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.author = inits.isInitialized("author") ? new jongwon.realworld.domain.member.QMember(forProperty("author"), inits.get("author")) : null;
        this.slug = inits.isInitialized("slug") ? new QSlug(forProperty("slug")) : null;
    }

}

