-- Entity mappings with Spring Boot's default snake_case naming.
-- Compatible with MySQL and H2. String columns retain the JPA default length.
CREATE TABLE member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,
    address VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL,
    url VARCHAR(255),
    bio VARCHAR(255),
    CONSTRAINT uk_member_address UNIQUE (address)
);

CREATE TABLE tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME(6),
    modified_at DATETIME(6),
    name VARCHAR(255) NOT NULL,
    CONSTRAINT uk_tag_name UNIQUE (name)
);

CREATE TABLE article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME(6),
    modified_at DATETIME(6),
    slug VARCHAR(255),
    title VARCHAR(255),
    description VARCHAR(255),
    body VARCHAR(255),
    author_id BIGINT NOT NULL,
    CONSTRAINT uk_article_slug UNIQUE (slug),
    CONSTRAINT fk_article_author FOREIGN KEY (author_id) REFERENCES member (id)
);

CREATE TABLE comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME(6),
    modified_at DATETIME(6),
    body VARCHAR(255) NOT NULL,
    article_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    CONSTRAINT fk_comment_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES member (id)
);

CREATE TABLE follow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME(6),
    modified_at DATETIME(6),
    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,
    CONSTRAINT UK_FOLLOWER_ID_FOLLOWEE_ID UNIQUE (follower_id, followee_id),
    CONSTRAINT fk_follow_follower FOREIGN KEY (follower_id) REFERENCES member (id),
    CONSTRAINT fk_follow_followee FOREIGN KEY (followee_id) REFERENCES member (id)
);

CREATE TABLE article_tag (
    article_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (article_id, tag_id),
    CONSTRAINT fk_article_tag_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_article_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (id)
);

CREATE TABLE article_favorite (
    article_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    PRIMARY KEY (article_id, memder_id),
    CONSTRAINT fk_article_favorite_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_article_favorite_member FOREIGN KEY (memder_id) REFERENCES member (id)
);
