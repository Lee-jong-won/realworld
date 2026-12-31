CREATE TABLE member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    address VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL,
    url VARCHAR(255),
    bio VARCHAR(255),

    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,

    CONSTRAINT uk_member_address UNIQUE (address),
    INDEX idx_member_username (username)
);

CREATE TABLE tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(255) NOT NULL,

    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,

    CONSTRAINT uk_tag_name UNIQUE (name)
);

CREATE TABLE article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    slug VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL ,
    body TEXT NOT NULL ,
    author_id BIGINT NOT NULL,

    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,

    CONSTRAINT uk_article_slug UNIQUE (slug),
    CONSTRAINT fk_article_author FOREIGN KEY (author_id) REFERENCES member (id),
    INDEX idx_article_created_at (created_at)
);

CREATE TABLE comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    body VARCHAR(255) NOT NULL,
    article_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,

    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,

    CONSTRAINT fk_comment_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES member (id)
);

CREATE TABLE follow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,

    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,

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
    PRIMARY KEY (article_id, member_id),
    CONSTRAINT fk_article_favorite_article FOREIGN KEY (article_id) REFERENCES article (id),
    CONSTRAINT fk_article_favorite_member FOREIGN KEY (member_id) REFERENCES member (id)
);
