package jongwon.realworld.application.tag;

import jongwon.realworld.application.tag.provided.TagFinder;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.tag.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagQueryService implements TagFinder {

  private final TagRepository tagRepository;

  @Override
  public List<Tag> findAll() {
    return tagRepository.findAll();
  }
}
