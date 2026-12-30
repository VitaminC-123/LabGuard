package com.labguard.identity.application;

import com.labguard.identity.domain.User;
import com.labguard.identity.domain.UserRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtEncoder jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public String login(String username, String password) {
        User user = users.findByUsername(username);
        if (user == null || password == null || !encoder.matches(password, user.passwordHash())) {
                       org.slf4j.LoggerFactory.getLogger(getClass()).warn(
                    "登录失败 username=[{}] userExists={} passwordLength={}",
                    username, user != null, password == null ? 0 : password.length());
           throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        var claims = JwtClaimsSet.builder()
                .subject(user.username())
                .claim("role", user.role())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(Duration.ofHours(8)))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
