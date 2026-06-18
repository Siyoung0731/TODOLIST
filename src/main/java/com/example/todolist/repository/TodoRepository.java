package com.example.todolist.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todolist.entity.Todo;
import com.example.todolist.entity.User;

public interface TodoRepository extends JpaRepository<Todo, Long> {
  List<Todo> findByUserOrderByIdDesc(User user);

  List<Todo> findByUserAndDueDateBetweenOrderByDueDateAsc(
    User user,
    LocalDate startDate,
    LocalDate endDate
  );
}
