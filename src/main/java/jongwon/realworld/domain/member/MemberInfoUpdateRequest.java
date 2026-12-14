package jongwon.realworld.domain.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record MemberInfoUpdateRequest(
    @NotNull @Email String email,
    @NotNull @Size(min = 5, max = 20) String username,
    @NotNull @Size(min = 8, max = 100) String password,
    @URL String image,
    @Size(max = 20) String bio) {}
