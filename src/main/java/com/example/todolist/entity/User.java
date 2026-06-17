package com.example.todolist.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String email;

  private String password;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Role role;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private LoginProvider provider;

  private String providerId;
  
  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;

  // 인자 주입 생성자
  public User(String email, String password, String name) {
    this.email = email;
    this.password = password;
    this.name = name;
    this.role = Role.USER;
    this.provider = LoginProvider.LOCAL;
  }
  // 권한 방식 구분(일반, 관리자)
  public enum Role {
    USER, ADMIN
  }
  // Login 방식 구분(local, google, naver, kakao)
  public enum LoginProvider {
    LOCAL, GOOGLE, NAVER, KAKAO
  }
}

