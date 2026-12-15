package jongwon.realworld.application.member.required.query;

public record MemberView(String username,
                         String bio,
                         String image,
                         boolean following) {
}
