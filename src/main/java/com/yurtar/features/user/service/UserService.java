package com.yurtar.features.user.service;

import com.yurtar.features.jwt_auth.service.JwtService;
import com.yurtar.features.user.dto.UserAuthDto;
import com.yurtar.features.user.entity.User;
import com.yurtar.features.user.repository.UserRepository;
import com.yurtar.utils.Mapper;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

  private UserRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  @Override @NullMarked
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    return repository.findByEmail(email).orElseThrow(
            () -> new UsernameNotFoundException("User not found with email: " + email)
    );
  }

  public ResponseTokenDto registerUser(UserAuthDto userAuthDto) {

    // maybe check if username already exists here

    Optional<User> userFoundByUsername = repository.findByEmail(userAuthDto.getEmail());
    if(userFoundByUsername.isPresent()) {
      throw new AlreadyExistsException(
              String.format("User with username %s already exists", userAuthDto.getEmail())
      );
    }

    User newUser = Mapper.MapToUser(userAuthDto);
    newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));

    User savedUser = repository.save(newUser);

    // Here user should get jwt and refresh token, but something is wrong

    UserDetails userDetails = loadUserByUsername(savedUser.getUsername());
    Authentication authentication = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(authentication);

    String accessToken = jwtService.generateToken(authentication.getName());
    String refreshToken = refreshTokenService.createRefreshToken(savedUser).getToken();

    //

    return new ResponseTokenDto(accessToken, "Bearer", refreshToken);
  }
}
