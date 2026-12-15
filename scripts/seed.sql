-- MySQL 8+, InnoDB. Run src/main/resources/schema.sql first.
-- Application tables must be empty on first run; stop application writes until complete.
-- Dedicated connection, autocommit enabled. Loading this file DOES NOT insert seed data.
-- Start/resume: CALL seed_realworld(10000);
-- 63,500,100 application rows. Checkpoint table adds one control row.
-- Do not reload procedure definitions while a CALL is running.
USE realworld;

CREATE TABLE IF NOT EXISTS seed_progress_v3 (
    seed_name VARCHAR(64) PRIMARY KEY,
    stage INT NOT NULL,
    rows_done BIGINT NOT NULL,
    base_time DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

DROP PROCEDURE IF EXISTS seed_realworld;
DELIMITER $$
CREATE PROCEDURE seed_realworld(IN p_batch INT)
SQL SECURITY INVOKER
BEGIN
    DECLARE v_stage INT;
    DECLARE v_done BIGINT;
    DECLARE v_target BIGINT;
    DECLARE v_end BIGINT;
    DECLARE v_base DATETIME(6);
    DECLARE v_locked INT DEFAULT 0;
    DECLARE v_inserted BIGINT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        DROP TEMPORARY TABLE IF EXISTS seed_numbers;
        IF v_locked = 1 THEN DO RELEASE_LOCK('realworld.seed.v1'); END IF;
        RESIGNAL;
    END;

    IF p_batch IS NULL OR p_batch < 1 OR p_batch > 100000 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'batch must be 1..100000';
    END IF;
    SELECT GET_LOCK('realworld.seed.v1', 0) INTO v_locked;
    IF v_locked IS NULL OR v_locked <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Another seed is running';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM seed_progress_v3 WHERE seed_name = 'distribution-v3') THEN
        IF EXISTS (SELECT 1 FROM member LIMIT 1)
            OR EXISTS (SELECT 1 FROM tag LIMIT 1)
            OR EXISTS (SELECT 1 FROM article LIMIT 1)
            OR EXISTS (SELECT 1 FROM comment LIMIT 1)
            OR EXISTS (SELECT 1 FROM article_tag LIMIT 1)
            OR EXISTS (SELECT 1 FROM article_favorite LIMIT 1)
            OR EXISTS (SELECT 1 FROM follow LIMIT 1) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'First run requires empty application tables; existing data is never deleted';
        END IF;
        START TRANSACTION;
        INSERT INTO seed_progress_v3 VALUES ('distribution-v3', 1, 0, NOW(6), NOW(6));
        COMMIT;
    END IF;

    SELECT stage, rows_done, base_time INTO v_stage, v_done, v_base
    FROM seed_progress_v3 WHERE seed_name = 'distribution-v3';

    DROP TEMPORARY TABLE IF EXISTS seed_numbers;
    CREATE TEMPORARY TABLE seed_numbers (n INT PRIMARY KEY) ENGINE=InnoDB;
    INSERT INTO seed_numbers
    SELECT a.n + b.n*10 + c.n*100 + d.n*1000 + e.n*10000
    FROM (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) c
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) d
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) e
    WHERE a.n + b.n*10 + c.n*100 + d.n*1000 + e.n*10000 < p_batch;

    -- r = zero-based article rank. Bijective ID permutation:
    -- article_id = MOD(r*104729+123457,4000000)+1
    -- member_id  = MOD(member_rank*104729+1987,500000)+1
    -- These fixed permutations mix IDs reproducibly; they are not random graphs.
    WHILE v_stage <= 7 DO
        SET v_target = CASE v_stage
            WHEN 1 THEN 500000 WHEN 2 THEN 100 WHEN 3 THEN 4000000
            WHEN 4 THEN 10000000 WHEN 5 THEN 10000000
            WHEN 6 THEN 24000000 WHEN 7 THEN 15000000 END;
        SET v_end = LEAST(v_done + p_batch, v_target);
        START TRANSACTION;

        IF v_stage = 1 THEN
            INSERT INTO member (id,address,password_hash,username,bio,created_at,modified_at)
            SELECT k+1,CONCAT('seed',k+1,'@example.com'),'password1234',
                   CONCAT('seed-user-',k+1),'Generated seed member',
                   TIMESTAMPADD(DAY,-366,v_base),TIMESTAMPADD(DAY,-366,v_base)
            FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ORDER BY k;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 2 THEN
            INSERT INTO tag (id,name,created_at,modified_at)
            SELECT k+1,CONCAT('seed-tag-',k+1),
                   TIMESTAMPADD(DAY,-366,v_base),TIMESTAMPADD(DAY,-366,v_base)
            FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ORDER BY k;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 3 THEN
            -- Member ranks: 200K without posts, 150K with 2, 100K with 12, 50K with 50.
            -- Bodies: 60% exactly 512 bytes, 30% 2048 bytes, 10% 8192 bytes.
            -- Creation times are evenly spaced over 365 days, independently of ID.
            INSERT INTO article (id,slug,title,description,body,author_id,created_at,modified_at)
            SELECT aid,CONCAT('seed-article-',aid),CONCAT('Seed Article ',aid),
                   CONCAT('Description for article ',aid),
                   RPAD(CONCAT('Article ',aid,CHAR(10)),
                        CASE WHEN MOD(k,10)<6 THEN 512 WHEN MOD(k,10)<9 THEN 2048 ELSE 8192 END,
                        'Seed article body. '),
                   MOD(m*104729+1987,500000)+1,ts,ts
            FROM (
                SELECT k,MOD(k*104729+123457,4000000)+1 aid,
                    CASE WHEN k<300000 THEN 200000+FLOOR(k/2)
                         WHEN k<1500000 THEN 350000+FLOOR((k-300000)/12)
                         ELSE 450000+FLOOR((k-1500000)/50) END m,
                    TIMESTAMPADD(SECOND,
                        FLOOR(MOD(k*15485863+76543,4000000)*31536000/4000000),
                        TIMESTAMPADD(DAY,-365,v_base)) ts
                FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ) a ORDER BY aid;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 4 THEN
            -- Ranks 0..1.6M: 0 comments; 1.6M..2.8M: 1;
            -- 2.8M..3.6M: 5; 3.6M..4M: 12.
            -- Join only the current batch, to guarantee comments are after their article.
            INSERT INTO comment (id,body,article_id,author_id,created_at,modified_at)
            SELECT c.k+1,CONCAT('Seed comment ',c.k+1),a.id,
                   MOD(c.k*104729+7919,500000)+1,
                   TIMESTAMPADD(SECOND,
                     1+FLOOR((TIMESTAMPDIFF(SECOND,a.created_at,v_base)-1)
                         *MOD(c.k*7919+17,1000000)/1000000),a.created_at),
                   TIMESTAMPADD(SECOND,
                     1+FLOOR((TIMESTAMPDIFF(SECOND,a.created_at,v_base)-1)
                         *MOD(c.k*7919+17,1000000)/1000000),a.created_at)
            FROM (
                SELECT k,CASE WHEN k<1200000 THEN 1600000+k
                    WHEN k<5200000 THEN 2800000+FLOOR((k-1200000)/5)
                    ELSE 3600000+FLOOR((k-5200000)/12) END r
                FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ) c
            JOIN article a ON a.id=MOD(c.r*104729+123457,4000000)+1
            ORDER BY c.k;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 5 THEN
            -- Two tags per article, plus a third for half the articles.
            -- Exactly 70% of links use tags 1..20; 30% use tags 21..100.
            -- Different slots always select different tags within each article.
            INSERT INTO article_tag (article_id,tag_id)
            SELECT MOD(r*104729+123457,4000000)+1,
                   CASE WHEN MOD(r,10)<7 THEN MOD(FLOOR(r/10)+slot*7,20)+1
                        ELSE MOD(FLOOR(r/10)+slot*17,80)+21 END
            FROM (
                SELECT CASE WHEN k<8000000 THEN FLOOR(k/2) ELSE k-8000000 END r,
                       CASE WHEN k<8000000 THEN MOD(k,2) ELSE 2 END slot
                FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ) t ORDER BY r,slot;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 6 THEN
            -- Rank bands: 50% have 5, 30% have 6, 15% have 8, 5% have 10 likes.
            -- Each slot uses a distinct non-author member.
            INSERT INTO article_favorite (article_id,member_id)
            SELECT MOD(r*104729+123457,4000000)+1,
                   MOD(MOD(m*104729+1987,500000)+1+MOD(r*37,499980)+slot,500000)+1
            FROM (
                SELECT r,slot,
                    CASE WHEN r<300000 THEN 200000+FLOOR(r/2)
                         WHEN r<1500000 THEN 350000+FLOOR((r-300000)/12)
                         ELSE 450000+FLOOR((r-1500000)/50) END m
                FROM (
                    SELECT CASE WHEN k<10000000 THEN FLOOR(k/5)
                          WHEN k<17200000 THEN 2000000+FLOOR((k-10000000)/6)
                          WHEN k<22000000 THEN 3200000+FLOOR((k-17200000)/8)
                          ELSE 3800000+FLOOR((k-22000000)/10) END r,
                        CASE WHEN k<10000000 THEN MOD(k,5)
                          WHEN k<17200000 THEN MOD(k-10000000,6)
                          WHEN k<22000000 THEN MOD(k-17200000,8)
                          ELSE MOD(k-22000000,10) END slot
                    FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
                ) f
            ) p ORDER BY r,slot;
            SET v_inserted=ROW_COUNT();

        ELSEIF v_stage = 7 THEN
            -- Permuted ring: each member follows next 30, and has exactly 30 followers.
            -- No self-follow, duplicate pair, or automatic reciprocal edge.
            INSERT INTO follow (id,follower_id,followee_id,created_at,modified_at)
            SELECT k+1,MOD(FLOOR(k/30)*104729+1987,500000)+1,
                   MOD((FLOOR(k/30)+MOD(k,30)+1)*104729+1987,500000)+1,
                   v_base,v_base
            FROM (SELECT v_done+n k FROM seed_numbers WHERE n<v_end-v_done) s
            ORDER BY k;
            SET v_inserted=ROW_COUNT();
        END IF;

        -- Never silently skip rows: abort the entire batch if generation is incomplete.
        IF v_inserted <> v_end-v_done THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Unexpected batch row count; rolled back';
        END IF;
        UPDATE seed_progress_v3
        SET stage=IF(v_end=v_target,v_stage+1,v_stage),
            rows_done=IF(v_end=v_target,0,v_end),updated_at=NOW(6)
        WHERE seed_name='distribution-v3';
        COMMIT;
        IF v_end=v_target THEN
            SET v_stage=v_stage+1;
            SET v_done=0;
        ELSE
            SET v_done=v_end;
        END IF;
    END WHILE;
    DROP TEMPORARY TABLE seed_numbers;
    DO RELEASE_LOCK('realworld.seed.v1');
    SET v_locked=0;
    SELECT * FROM seed_progress_v3 WHERE seed_name='distribution-v3';
END$$
DELIMITER ;

-- Start or resume. No insertion is triggered automatically by loading this file.
-- CALL seed_realworld(10000);

-- Run in another connection to monitor committed progress:
-- SELECT stage, rows_done, updated_at,
-- CASE stage WHEN 1 THEN 'member' WHEN 2 THEN 'tag' WHEN 3 THEN 'article'
-- WHEN 4 THEN 'comment' WHEN 5 THEN 'article_tag' WHEN 6 THEN 'article_favorite'
-- WHEN 7 THEN 'follow' ELSE 'complete' END AS current_table,
-- CASE stage WHEN 1 THEN 0 WHEN 2 THEN 500000 WHEN 3 THEN 500100
-- WHEN 4 THEN 4500100 WHEN 5 THEN 14500100 WHEN 6 THEN 24500100
-- WHEN 7 THEN 48500100 ELSE 63500100 END + rows_done AS total_rows_done
-- FROM seed_progress_v3 WHERE seed_name='distribution-v3';
-- stage=8 means complete. Repeating CALL after completion adds nothing.
-- Password: password1234 (local plaintext encoder).
-- Keep checkpoint table for resumability. Older seed data is not compatible with v3.
