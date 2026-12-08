package jongwon.realworld.application.tag.provided;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.tag.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class TagFinderTest {

    @Autowired
    TagRepository tagRepository;

    @Autowired
    TagFinder tagFinder;

    @BeforeEach
    void setUp(){
        tagRepository.save(new Tag("Spring"));
        tagRepository.save(new Tag("JPA"));
        tagRepository.save(new Tag("MyBatis"));
    }

    @Test
    void findAll(){
        List<Tag> tags = tagFinder.findAll();

        assertThat(tags.size()).isEqualTo(3);
    }

}