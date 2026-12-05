package jongwon.realworld.application.tag;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.tag.provided.TagFinder;
import jongwon.realworld.application.tag.required.TagRepository;
import jongwon.realworld.domain.tag.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TagService implements TagFinder {

    private final TagRepository tagRepository;

    @Override
    public List<Tag> findAll() {
        return tagRepository.findAll();
    }
}
