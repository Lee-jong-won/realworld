package jongwon.realworld.adapter.webapi;

import java.util.ArrayList;
import java.util.List;
import jongwon.realworld.adapter.webapi.dto.TagResponse;
import jongwon.realworld.application.tag.provided.TagFinder;
import jongwon.realworld.domain.tag.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TagApi {

  private final TagFinder tagFinder;

  @GetMapping("/api/tags")
  public List<TagResponse> getTags() {
    List<Tag> tags = tagFinder.findAll();
    List<TagResponse> tagResponses = new ArrayList<>();
    for (Tag tag : tags) {
      TagResponse tagResponse = new TagResponse(tag.getName());
      tagResponses.add(tagResponse);
    }
    return tagResponses;
  }
}
