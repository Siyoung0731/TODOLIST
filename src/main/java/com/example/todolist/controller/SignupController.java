package com.example.todolist.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.todolist.entity.SignupRequest;
import com.example.todolist.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SignupController {

  private final UserService userService;

  @GetMapping("/signup")
  public String signupForm(Model model) {
    model.addAttribute("signupRequest", new SignupRequest());
    return "signup";
  }
  @PostMapping("/signup")
  public String signup(@Valid @ModelAttribute SignupRequest request,
    BindingResult bindingResult) {
    if(bindingResult.hasErrors()) {
      return "signup";
    } 

    userService.signup(request);

    return "redirect:/login";
  }
}
