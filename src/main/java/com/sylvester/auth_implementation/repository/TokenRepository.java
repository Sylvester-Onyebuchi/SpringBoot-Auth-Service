package com.sylvester.auth_implementation.repository;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;


import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class TokenRepository {
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ACCESS_TOKEN_KEY_PREFIX= "user:access:";
    private static final String REFRESH_TOKEN_KEY_PREFIX = "user:refresh:";

    private static final String ACCESS_BLACKLIST_PREFIX = "blacklist:access:";
    private static final String REFRESH_BLACKLIST_PREFIX = "blacklist:refresh:";


    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenExpiration;

    public void storeTokens(
            String username,
            String accessToken,
            String refreshToken
    ){
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        redisTemplate.opsForValue().set(accessKey, accessToken);
        redisTemplate.expire(accessKey, expiration, TimeUnit.MILLISECONDS);
        String refreshKey = REFRESH_TOKEN_KEY_PREFIX + username;
        redisTemplate.opsForValue().set(refreshKey, refreshToken);
        redisTemplate.expire(refreshKey, refreshTokenExpiration, TimeUnit.MILLISECONDS);
    }

    public String getAccessToken(String username){
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        return getToken(accessKey);
    }

    public String getRefreshToken(String username){
        String accessKey = REFRESH_TOKEN_KEY_PREFIX + username;
        return getToken(accessKey);
    }

    public void removeAllTokens(String username){
        String accessToken = getAccessToken(username);
        String refreshToken = getRefreshToken(username);
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        String refreshKey = REFRESH_TOKEN_KEY_PREFIX + username;
        redisTemplate.delete(accessKey);
        redisTemplate.delete(refreshKey);

        if (accessToken != null){
            blacklistTokenAccessToken(accessToken, expiration);
        }
        if (refreshToken != null){
            blacklistTokenRefreshToken(refreshToken, refreshTokenExpiration);
        }
    }

    public boolean isAccessTokenBlacklisted(String token){
        String accessKey = ACCESS_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(accessKey));

    }

    public boolean isRefreshTokenBlacklisted(String token){
        String refreshKey = REFRESH_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(refreshKey));
    }

    public void removeAccessToken(String username){
        String accessToken = getAccessToken(username);
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        redisTemplate.delete(accessKey);
        if (accessToken != null){
            blacklistTokenAccessToken(accessToken, expiration);
        }

    }

    private void blacklistTokenAccessToken(String accessToken, long expiration){
        String key = ACCESS_BLACKLIST_PREFIX + accessToken;
        redisTemplate.opsForValue().set(key, "blacklisted");
        redisTemplate.expire(key, expiration, TimeUnit.MILLISECONDS);
    }

    private void blacklistTokenRefreshToken(String refreshToken, long expiration){
        String key = REFRESH_BLACKLIST_PREFIX + refreshToken;
        redisTemplate.opsForValue().set(key, "blacklisted");
        redisTemplate.expire(key, expiration, TimeUnit.MILLISECONDS);
    }




    private String getToken(String accessKey){
        Object token = redisTemplate.opsForValue().get(accessKey);
        return token != null ? token.toString() : null;
    }


}
