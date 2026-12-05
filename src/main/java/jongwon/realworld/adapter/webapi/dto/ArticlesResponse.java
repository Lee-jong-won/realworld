package jongwon.realworld.adapter.webapi.dto;

import java.util.List;

public record ArticlesResponse(List<ArticleResponse> responses,
                               int responseCount) {
}
