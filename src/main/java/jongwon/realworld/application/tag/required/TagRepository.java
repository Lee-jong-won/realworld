package jongwon.realworld.application.tag.required;

import jongwon.realworld.domain.tag.Tag;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends Repository<Tag, Long> {

  Tag save(Tag tag);

  Optional<Tag> findByName(String name);

  List<Tag> findAll();

  void deleteAll();
}
