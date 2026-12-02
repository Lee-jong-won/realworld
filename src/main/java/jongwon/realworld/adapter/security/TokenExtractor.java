package jongwon.realworld.adapter.security;

public class TokenExtractor {

    private static final String HEADER_PREFIX = "Token ";

    public static String extractToken(String authorizationHeader){
        if(authorizationHeader == null || authorizationHeader.isBlank())
            return null;
        else if(authorizationHeader.length() < HEADER_PREFIX.length())
            return null;
        else if(!HEADER_PREFIX.equals(authorizationHeader.substring(0, HEADER_PREFIX.length())))
            return null;
        else
            return authorizationHeader.substring(HEADER_PREFIX.length());
    }

}
