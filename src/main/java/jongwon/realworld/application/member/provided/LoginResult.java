package jongwon.realworld.application.member.provided;

import jongwon.realworld.domain.member.Member;

public record LoginResult(Member member,
                          String token) {
}
