package com.myapp.blog_backend.auth;

import com.myapp.blog_backend.common.InvalidPostException;
import com.myapp.blog_backend.common.InvalidRefreshTokenException;
import com.myapp.blog_backend.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration lifetime;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${app.auth.refresh-lifetime}")Duration lifetime) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.lifetime = lifetime;
    }
    
    @Transactional
    public String issue(User user){
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        //Normal Base64 uses characters such as + and /.
        //RL-safe Base64 replaces them:
        // + becomes - , / becomes _
        //also adds = characters at the end, withoutPadding removes it
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(user,hash(raw), Instant.now().plus(lifetime)));
        return raw;
    }

    @Transactional
    public void revoke(String raw){
        refreshTokenRepository.findByTokenHash(hash(raw))
                .ifPresent(token->token.revoke());
    }

    @Transactional
    public User destroy(String raw){
        RefreshToken token = refreshTokenRepository.findByTokenHash((hash(raw)))
                .orElseThrow(()-> new InvalidRefreshTokenException());
        if (token.isExpired() || token.isRevoked()) throw new InvalidRefreshTokenException();

        token.revoke();
        return token.getUser();
    }
    
    private String hash(String raw) {
       try {
           MessageDigest digest = MessageDigest.getInstance("SHA-256");
           byte[] input = raw.getBytes(StandardCharsets.UTF_8);
           byte[] hashBytes = digest.digest(input);
           String hashString = HexFormat.of().formatHex(hashBytes);

           return hashString;
       } catch (NoSuchAlgorithmException e) {
           throw new IllegalStateException(e);
       }
    }
    
}
