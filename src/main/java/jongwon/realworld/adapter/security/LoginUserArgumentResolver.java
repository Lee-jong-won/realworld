package jongwon.realworld.adapter.security;

import jakarta.servlet.http.HttpServletRequest;
import jongwon.realworld.application.member.required.MemberRepository;
import jongwon.realworld.application.member.required.TokenProvider;
import jongwon.realworld.domain.member.Email;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import static jongwon.realworld.adapter.security.TokenExtractor.extractToken;

@Component
@RequiredArgsConstructor
public class LoginUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final TokenProvider tokenProvider;
    private final MemberRepository memberRepository;

    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginMember.class);
    }

    @Override
    public @Nullable Object resolveArgument(MethodParameter parameter,
                                            @Nullable ModelAndViewContainer mavContainer,
                                            NativeWebRequest webRequest,
                                            @Nullable WebDataBinderFactory binderFactory) throws Exception {
        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();
        String token = extractToken(request.getHeader(AUTHORIZATION_HEADER));
        String loginEmail = tokenProvider.verifyToken(token);
        Member loginMember = find(loginEmail);

        return loginMember;
    }

    private Member find(String email){
        return memberRepository.findByEmail(new Email(email)).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 유저 입니다.")
        );
    }

}
