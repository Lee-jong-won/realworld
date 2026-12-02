package jongwon.realworld.adapter.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jongwon.realworld.application.required.TokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class JwtTokenProvider implements TokenProvider {

    private final Integer expirationTime;
    private final String signKey;
    private final String issuer;

    public JwtTokenProvider(@Value("${token.expiration}") Integer expirationTime,
                            @Value("${token.signKey}") String signKey,
                            @Value("${token.issuer}") String issuer){
        this.expirationTime = expirationTime;
        this.signKey = signKey;
        this.issuer = issuer;
    }

    @Override
    public String createToken(String email) {
        LocalDateTime currentTime = LocalDateTime.now();
        return Jwts.builder()
                .setSubject(email)
                .setIssuer(issuer)
                .setIssuedAt(Date.from(currentTime.atZone(ZoneId.systemDefault()).toInstant()))
                .setExpiration(Date.from(currentTime
                        .plusMinutes(expirationTime)
                        .atZone(ZoneId.systemDefault()).toInstant()))
                .signWith(Keys.hmacShaKeyFor(signKey.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    @Override
    public String verifyToken(String token) {
        try {
            Jws<Claims> claims = Jwts.
                    parserBuilder().
                    setSigningKey(signKey.getBytes(StandardCharsets.UTF_8)).
                    build().
                    parseClaimsJws(token);
            return claims.getBody().getSubject();
        } catch(ExpiredJwtException e){
            throw new ExpiredTokenException("로그인 세션이 만료되었습니다.");
        } catch(UnsupportedJwtException | MalformedJwtException | IllegalArgumentException e){
            throw new WrongTokenFormatException("잘못된 토큰 형식 입니다");
        } catch(SignatureException e){
            throw new IllegalStateException("서명키가 잘못되었습니다");
        }
    }

}
