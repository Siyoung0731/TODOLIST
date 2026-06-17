package com.example.todolist.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.todolist.entity.SignupRequest;
import com.example.todolist.entity.User;
import com.example.todolist.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  // 회원가입
  public void signup(SignupRequest request) {
    if(userRepository.existsByEmail(request.getEmail())) {
      throw new IllegalArgumentException("이미 가입된 이메일입니다.");
    }
    // 비밀번호 암호화
    String encodedPassword = passwordEncoder.encode(request.getPassword());

    User user = new User(
      request.getEmail(),
      encodedPassword,
      request.getName()
    );

    userRepository.save(user);
  }
}
