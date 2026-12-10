package jongwon.realworld.application.tag.provided;

import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.tag.Tag;
import jongwon.realworld.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


class TagFinderTest extends IntegrationTest {

  @Autowired TagRepository tagRepository;

  @BeforeEach
  void setUp() {
    tagRepository.save(new Tag("Spring"));
    tagRepository.save(new Tag("JPA"));
    tagRepository.save(new Tag("MyBatis"));
  }

  @Test
  void findAll() {
    List<Tag> tags = tagFinder.findAll();

    assertThat(tags.size()).isEqualTo(3);
  }
}
