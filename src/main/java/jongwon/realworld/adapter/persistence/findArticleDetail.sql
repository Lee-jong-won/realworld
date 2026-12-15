select a1_0.slug,
       a1_0.title,
       a1_0.description,
       a1_0.body,
       a1_0.created_at,
       a1_0.modified_at,
       a2_0.username,
       a2_0.bio,
       a2_0.url,
       (select count(f1_0.member_id)
        from article a3_0
                 join article_favorite f1_0 on a3_0.id = f1_0.article_id
        where a3_0.id = a1_0.id),
       exists(select 1
              from article a4_0
                       join article_favorite f2_0 on a4_0.id = f2_0.article_id
              where a4_0.id = a1_0.id
                and f2_0.member_id = ?),
       exists(select 1 from follow f3_0 where f3_0.follower_id = ? and f3_0.followee_id = a2_0.id),
       t1_1.name
from article a1_0
         join member a2_0 on a2_0.id = a1_0.author_id
         left join article_tag t1_0 on a1_0.id = t1_0.article_id
         left join tag t1_1 on t1_1.id = t1_0.tag_id
where a1_0.slug = ?
order by t1_1.name
