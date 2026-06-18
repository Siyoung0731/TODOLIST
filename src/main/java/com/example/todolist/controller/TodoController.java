package com.example.todolist.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.todolist.dto.CalendarDay;
import com.example.todolist.entity.Todo;
import com.example.todolist.entity.TodoRequest;
import com.example.todolist.entity.User;
import com.example.todolist.security.CustomUserDetails;
import com.example.todolist.service.TodoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TodoController {
  private final TodoService todoService;

  // 내 Todo 목록 조회
  // todos.html 화면 출력
  @GetMapping("/todos")
  public String todosList(@AuthenticationPrincipal CustomUserDetails userDetails, 
                          @RequestParam(name = "year", required = false) Integer year,
                          @RequestParam(name = "month", required = false) Integer month, 
                           Model model) {
    User user = userDetails.getUser();

    LocalDate today = LocalDate.now();

    int selectedYear = year != null ? year : today.getYear();
    int selectedMonth = month != null ? month : today.getMonthValue();

    LocalDate firstDay = LocalDate.of(selectedYear, selectedMonth, 1);
    LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());

    List<Todo> todos = todoService.findTodosByMonth(user, firstDay, lastDay);

    Map<LocalDate, List<Todo>> todoMap = todos.stream()
                            .collect(Collectors.groupingBy(Todo::getDueDate));

    List<CalendarDay> calendarDays = new ArrayList<>();

    for(int day = 1; day <= firstDay.lengthOfMonth(); day++) {
      LocalDate date = LocalDate.of(selectedYear, selectedMonth, day);

      List<Todo> todosForDate = todoMap.getOrDefault(date, new ArrayList<>());

      calendarDays.add(new CalendarDay(date, true, todosForDate));
    }

    model.addAttribute("calendarDays", calendarDays);
    model.addAttribute("todoRequest", new TodoRequest());
    model.addAttribute("year", selectedYear);
    model.addAttribute("month", selectedMonth);

    return "todos";
  }
  // 작성 -> 새 Todo 저장
  // 다시 /todos 목록으로 이동
  @PostMapping("/todos")
  public String createTodo(@Valid @ModelAttribute TodoRequest request, 
    BindingResult bindingResult,
    @AuthenticationPrincipal CustomUserDetails userDetails,
    Model model) {
      User user = userDetails.getUser();

      if(bindingResult.hasErrors()) {
        model.addAttribute("todos", todoService.findTodos(user));
        return "todos";
      }
      todoService.createTodo(request, user);

      return "redirect:/todos";
    }
    // 완료
    @PostMapping("/todos/{id}/toggle")
    public String toggleTodo(@PathVariable("id") Long id, 
      @AuthenticationPrincipal CustomUserDetails userDetails) {
        todoService.toggleTodo(id, userDetails.getUser());
        return "redirect:/todos";
      }

    // 삭제
    @PostMapping("/todos/{id}/delete")
    public String deleteTodo(@PathVariable("id") Long id, 
      @AuthenticationPrincipal CustomUserDetails userDetails) {
        todoService.deleteTodo(id, userDetails.getUser());

        return "redirect:/todos";
    }
}
