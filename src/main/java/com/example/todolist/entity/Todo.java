package com.example.todolist.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Todo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  private String content;

  @Column(nullable = false)
  private boolean completed = false;

  @Column(nullable = false)
  private LocalDate dueDate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false) // User 와 Todo id로 조인
  private User user;

  public Todo(String title, String content, LocalDate dueDate, User user) {
    this.title = title;
    this.content = content;
    this.dueDate = dueDate;
    this.user = user;
  }
  public void update(String title, String content, LocalDate dueDate) {
    this.title = title;
    this.content = content;
    this.dueDate = dueDate;
  }
  public void toggleCompleted() {
    this.completed = !completed;
  }
  public boolean isOwner(User loginUser) {
    return this.user.getId().equals(loginUser.getId());
  }

  // JPA Auditing을 위한 필드 
  // JPA Auditing : 엔티티의 생성일자, 수정일자, 생성자, 수정자와 같은 데이터를 자동으로 DB에 반영해주는 기능
  @CreatedDate
  private LocalDateTime createdAt;

  @LastModifiedDate
  private LocalDateTime updatedAt;
}
