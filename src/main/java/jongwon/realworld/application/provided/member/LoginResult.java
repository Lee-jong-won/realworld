package jongwon.realworld.application.provided.member;

import jongwon.realworld.domain.member.Member;

public record LoginResult(Member member,
                          String token) {
}
