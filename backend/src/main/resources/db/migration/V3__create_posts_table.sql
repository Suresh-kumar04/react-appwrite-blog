CREATE TABLE posts(
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    author_id       BIGINT          NOT NULL,
    title           VARCHAR(200)    NOT NULL,
    slug            VARCHAR(255)    NOT NULL,
    content         LONGTEXT        NOT NULL,
    featured_image  VARCHAR(255)    NULL,
    status          VARCHAR(20)     NOT NULL,
    created_at      TIMESTAMP(6)    NOT NULL,
    updated_at      TIMESTAMP(6)    NOT NULL,
    CONSTRAINT uk_posts_slug UNIQUE(slug),
    CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users(id),
    INDEX idx_posts_status_created (status , created_at)
);