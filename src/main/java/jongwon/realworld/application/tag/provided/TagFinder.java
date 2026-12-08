package jongwon.realworld.application.tag.provided;

import java.util.List;
import jongwon.realworld.domain.tag.Tag;

public interface TagFinder {

  List<Tag> findAll();
}
