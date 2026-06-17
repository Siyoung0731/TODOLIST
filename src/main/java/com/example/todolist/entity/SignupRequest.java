package com.example.todolist.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {
  @NotBlank
  private String email;

  @NotBlank
  private String password;

  @NotBlank 
  private String name;
}
