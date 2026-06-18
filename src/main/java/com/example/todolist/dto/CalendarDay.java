package com.example.todolist.dto;

import java.time.LocalDate;
import java.util.List;

import com.example.todolist.entity.Todo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CalendarDay {
  private LocalDate date;
  private boolean currentMonth;
  private List<Todo> todos;
}
