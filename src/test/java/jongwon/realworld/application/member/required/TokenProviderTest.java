package jongwon.realworld.application.member.required;

import jongwon.realworld.adapter.security.ExpiredTokenException;
import jongwon.realworld.adapter.security.JwtTokenProvider;
import jongwon.realworld.adapter.security.WrongTokenFormatException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenProviderTest {

   @Test
   void verifyToken(){
       TokenProvider tokenProvider = new JwtTokenProvider(30,
               "jongwonsecret1234jongwonsecret1234jongwonsecret1234jongwonsecret1234", "jongwon");
       String token = tokenProvider.createToken("jongwon@realworld.app");

       String email = tokenProvider.verifyToken(token);

       assertThat(email).isEqualTo("jongwon@realworld.app");
   }

   @Test
   void verifyTokenFailExpired(){
       TokenProvider tokenProvider = new JwtTokenProvider(0,
               "jongwonsecret1234jongwonsecret1234jongwonsecret1234jongwonsecret1234", "jongwon");
       String token = tokenProvider.createToken("jongwon@realworld.app");

       assertThatThrownBy(() -> tokenProvider.verifyToken(token)).isInstanceOf(ExpiredTokenException.class);
   }

   @Test
   void verifyTokenFailWrongSignKey(){
       TokenProvider tokenProvider1 =  new JwtTokenProvider(
               30,
               "jongwonsecret1234jongwonsecret1234jongwonsecret1234jongwonsecret1234",
               "jongwon");
       String token = tokenProvider1.createToken("jongwon@realworld.app");
       TokenProvider tokenProvider2 =  new JwtTokenProvider(
               30,
               "jongwonsecret123jongwonsecret123jongwonsecret1234jongwonsecret123",
               "jongwon");

       assertThatThrownBy(() -> tokenProvider2.verifyToken(token)).isInstanceOf(IllegalStateException.class);
   }

   @Test
   void verifyTokenFailWrongFormat(){
       TokenProvider tokenProvider =  new JwtTokenProvider(
               30,
               "jongwonsecret1234jongwonsecret1234jongwonsecret1234jongwonsecret1234",
               "jongwon");

       assertThatThrownBy(() -> tokenProvider.verifyToken("jongwon1234"))
               .isInstanceOf(WrongTokenFormatException.class);
   }

}