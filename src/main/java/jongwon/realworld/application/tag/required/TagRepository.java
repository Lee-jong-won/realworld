package jongwon.realworld.application.tag.required;

import java.util.List;
import java.util.Optional;
import jongwon.realworld.domain.tag.Tag;
import org.springframework.data.repository.Repository;

public interface TagRepository extends Repository<Tag, Long> {

  Tag save(Tag tag);

  Optional<Tag> findByName(String name);

  List<Tag> findAll();

  void deleteAll();
}
