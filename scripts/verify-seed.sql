-- Optional, read-only verification AFTER completion. Large GROUP BY scans may take time.
USE realworld;
SELECT 'member' AS table_name,COUNT(*) AS actual,500000 AS expected FROM member
UNION ALL SELECT 'tag',COUNT(*),100 FROM tag
UNION ALL SELECT 'article',COUNT(*),4000000 FROM article
UNION ALL SELECT 'comment',COUNT(*),10000000 FROM comment
UNION ALL SELECT 'article_tag',COUNT(*),10000000 FROM article_tag
UNION ALL SELECT 'article_favorite',COUNT(*),24000000 FROM article_favorite
UNION ALL SELECT 'follow',COUNT(*),15000000 FROM follow;

-- Expected: 200000 members with 0 posts, 150000 with 2, 100000 with 12, 50000 with 50.
SELECT COALESCE(a.cnt,0) AS articles_per_member,COUNT(*) AS members
FROM member m LEFT JOIN (
 SELECT author_id,COUNT(*) cnt FROM article GROUP BY author_id
) a ON a.author_id=m.id GROUP BY COALESCE(a.cnt,0);

-- Expected: 1.6M articles with 0 comments, 1.2M with 1, 0.8M with 5, 0.4M with 12.
SELECT COALESCE(c.cnt,0) AS comments_per_article,COUNT(*) AS articles
FROM article a LEFT JOIN (
 SELECT article_id,COUNT(*) cnt FROM comment GROUP BY article_id
) c ON c.article_id=a.id GROUP BY COALESCE(c.cnt,0);

-- Expected: 2M articles with 5 likes, 1.2M with 6, 0.6M with 8, 0.2M with 10.
SELECT cnt AS likes_per_article,COUNT(*) AS articles FROM (
 SELECT article_id,COUNT(*) cnt FROM article_favorite GROUP BY article_id
) f GROUP BY cnt;

-- Expected: 2M articles with 2 tags, 2M with 3 tags.
SELECT cnt AS tags_per_article,COUNT(*) AS articles FROM (
 SELECT article_id,COUNT(*) cnt FROM article_tag GROUP BY article_id
) t GROUP BY cnt;
-- Expected: 7M popular-tag links, 3M other-tag links.
SELECT CASE WHEN tag_id<=20 THEN 'popular' ELSE 'other' END AS tag_group,COUNT(*)
FROM article_tag GROUP BY CASE WHEN tag_id<=20 THEN 'popular' ELSE 'other' END;

-- Both results: exactly 500000 members with degree=30.
SELECT cnt AS following,COUNT(*) AS members FROM (
 SELECT follower_id,COUNT(*) cnt FROM follow GROUP BY follower_id
) f GROUP BY cnt;
SELECT cnt AS followers,COUNT(*) AS members FROM (
 SELECT followee_id,COUNT(*) cnt FROM follow GROUP BY followee_id
) f GROUP BY cnt;
SELECT COUNT(*) AS self_follows_expected_zero FROM follow WHERE follower_id=followee_id;

-- Expected: 2.4M bodies of 512 bytes; 1.2M of 2048; 0.4M of 8192.
SELECT OCTET_LENGTH(body) AS body_bytes,COUNT(*) FROM article GROUP BY OCTET_LENGTH(body);
-- Month lengths differ, so uniformly spaced timestamps do not imply equal monthly counts.
SELECT DATE_FORMAT(created_at,'%Y-%m') AS month,COUNT(*) FROM article
GROUP BY DATE_FORMAT(created_at,'%Y-%m') ORDER BY month;

-- All counts below must be zero.
SELECT COUNT(*) AS invalid_article_times FROM article a
JOIN member m ON m.id=a.author_id
JOIN seed_progress_v3 p ON p.seed_name='distribution-v3'
WHERE a.created_at<=m.created_at OR a.created_at>p.base_time
   OR a.created_at<TIMESTAMPADD(DAY,-365,p.base_time);
SELECT COUNT(*) AS invalid_comment_times FROM comment c
JOIN article a ON a.id=c.article_id
JOIN seed_progress_v3 p ON p.seed_name='distribution-v3'
WHERE c.created_at<=a.created_at OR c.created_at>p.base_time;
