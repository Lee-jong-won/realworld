package jongwon.realworld.domain.article;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QSlug is a Querydsl query type for Slug
 */
@Generated("com.querydsl.codegen.DefaultEmbeddableSerializer")
public class QSlug extends BeanPath<Slug> {

    private static final long serialVersionUID = -84464611L;

    public static final QSlug slug = new QSlug("slug");

    public final StringPath value = createString("value");

    public QSlug(String variable) {
        super(Slug.class, forVariable(variable));
    }

    public QSlug(Path<Slug> path) {
        super(path.getType(), path.getMetadata());
    }

    public QSlug(PathMetadata metadata) {
        super(Slug.class, metadata);
    }

}

