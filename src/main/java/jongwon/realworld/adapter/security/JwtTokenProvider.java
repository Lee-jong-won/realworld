package jongwon.realworld.adapter.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jongwon.realworld.application.required.TokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class JwtTokenProvider implements TokenProvider {

    @Value("${token.expiration}")
    private Integer expirationTime;
    @Value("${token.signKey}")
    private String signKey;
    @Value("${token.issuer}")
    private String issuer;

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
}
