package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Member;

public record LoginResult(Member member,
                          String token) {
}
