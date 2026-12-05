/*
 기본 조건만 존재 (offset, limit)
 */
select distinct a1_0.id,
                a1_0.author_id,
                a1_0.body,
                a1_0.created_at,
                a1_0.description,
                a1_0.modified_at,
                a1_0.slug,
                a1_0.title
from article a1_0
         left join article_tag t1_0 on a1_0.id = t1_0.article_id
         left join article_favorite f1_0 on a1_0.id = f1_0.article_id
order by a1_0.created_at desc
offset ? rows fetch first ? rows only

/*
 모든 조건 존재
 */
select distinct a1_0.id,
                a1_0.author_id,
                a1_0.body,
                a1_0.created_at,
                a1_0.description,
                a1_0.modified_at,
                a1_0.slug,
                a1_0.title
from article a1_0
         left join article_tag t1_0 on a1_0.id = t1_0.article_id
         left join tag t1_1 on t1_1.id = t1_0.tag_id
         left join article_favorite f1_0 on a1_0.id = f1_0.article_id
         left join member f1_1 on f1_1.id = f1_0.memder_id
         join member a2_0 on a2_0.id = a1_0.author_id
where t1_1.name = ?
  and f1_1.username = ?
  and a2_0.username = ?
order by a1_0.created_at desc
offset ? rows fetch first ? rows only

/**
  일부 조건만 존재
 */
select distinct a1_0.id,
                a1_0.author_id,
                a1_0.body,
                a1_0.created_at,
                a1_0.description,
                a1_0.modified_at,
                a1_0.slug,
                a1_0.title
from article a1_0
         left join article_tag t1_0 on a1_0.id = t1_0.article_id
         left join article_favorite f1_0 on a1_0.id = f1_0.article_id
         left join member f1_1 on f1_1.id = f1_0.memder_id
         join member a2_0 on a2_0.id = a1_0.author_id
where f1_1.username = ?
  and a2_0.username = ?
order by a1_0.created_at desc
offset ? rows fetch first ? rows only
