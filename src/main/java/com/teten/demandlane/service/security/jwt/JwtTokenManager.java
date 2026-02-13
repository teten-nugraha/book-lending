package com.teten.demandlane.service.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.teten.demandlane.service.repository.UserRepository;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.model.UserRole;
import com.teten.demandlane.service.security.utils.SecurityConstants;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtTokenManager {

  private final JwtProperties jwtProperties;
  private final UserRepository userRepository;

  public String generateToken(User user) {

    final String username = user.getUsername();
    final UserRole userRole = user.getUserRole();

    // @formatter:off
    return JWT.create()
        .withSubject(username)
        .withIssuer(jwtProperties.getIssuer())
        .withClaim("role", userRole.name())
        .withClaim("id", user.getId())
        .withIssuedAt(new Date())
        .withExpiresAt(
            new Date(System.currentTimeMillis() + jwtProperties.getExpirationMinute() * 60 * 1000))
        .sign(Algorithm.HMAC256(jwtProperties.getSecretKey().getBytes()));
    // @formatter:on
  }

  public String getUsernameFromToken(String token) {

    final DecodedJWT decodedJWT = getDecodedJWT(token);

    return decodedJWT.getSubject();
  }

  public Long getUserIdFromAuthorizationHeader(String authorizationHeader) {

    if (StringUtils.isBlank(authorizationHeader) || !authorizationHeader.startsWith(SecurityConstants.TOKEN_PREFIX)) {
      throw new IllegalArgumentException("Invalid authorization header");
    }

    final String token = authorizationHeader.replace(SecurityConstants.TOKEN_PREFIX, StringUtils.EMPTY);
    return getDecodedJWT(token).getClaim("id").asLong();
  }

  public User getUserFromAuthorizationHeader(String authorizationHeader) {
    Long userId = getUserIdFromAuthorizationHeader(authorizationHeader);
    return userRepository.findById(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
  }

  public boolean validateToken(String token, String authenticatedUsername) {

    final String usernameFromToken = getUsernameFromToken(token);

    final boolean equalsUsername = usernameFromToken.equals(authenticatedUsername);
    final boolean tokenExpired = isTokenExpired(token);

    return equalsUsername && !tokenExpired;
  }

  private boolean isTokenExpired(String token) {

    final Date expirationDateFromToken = getExpirationDateFromToken(token);
    return expirationDateFromToken.before(new Date());
  }

  private Date getExpirationDateFromToken(String token) {

    final DecodedJWT decodedJWT = getDecodedJWT(token);

    return decodedJWT.getExpiresAt();
  }

  private DecodedJWT getDecodedJWT(String token) {

    final JWTVerifier jwtVerifier =
        JWT.require(Algorithm.HMAC256(jwtProperties.getSecretKey().getBytes())).build();

    return jwtVerifier.verify(token);
  }
}
