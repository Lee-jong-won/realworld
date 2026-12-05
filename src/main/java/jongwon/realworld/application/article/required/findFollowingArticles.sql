select a1_0.id,
       a1_0.author_id,
       a1_0.body,
       a1_0.created_at,
       a1_0.description,
       a1_0.modified_at,
       a1_0.slug,
       a1_0.title
from follow f1_0
         join article a1_0 on a1_0.author_id = f1_0.followee_id
where f1_0.follower_id = ?
order by a1_0.created_at desc
offset ? rows fetch first ? rows only

