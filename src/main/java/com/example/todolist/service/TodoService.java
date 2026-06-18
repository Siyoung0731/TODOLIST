package com.example.todolist.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.todolist.entity.Todo;
import com.example.todolist.entity.TodoRequest;
import com.example.todolist.entity.User;
import com.example.todolist.repository.TodoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {
  private final TodoRepository todoRepository;

  // Todo 생성
  public void createTodo(TodoRequest request, User user) {
    Todo todo = new Todo(
      request.getTitle(),
      request.getContent(),
      request.getDueDate(),
      user
    );
    todoRepository.save(todo);
  }
  // Todo 목록 조회
  @Transactional(readOnly = true)
  public List<Todo> findTodos(User user) {
    return todoRepository.findByUserOrderByIdDesc(user);
  }
  //Todo 수정
  public void updateTodo(Long todoId, TodoRequest request, User user) {
    Todo todo = findTodoById(todoId);

    validateOwner(todo, user);

    todo.update(request.getTitle(), request.getContent(), request.getDueDate());
  }
  //Todo 완료 처리
  public void toggleTodo(Long todoId, User user) {
    Todo todo = findTodoById(todoId);

    validateOwner(todo, user);

    todo.toggleCompleted();
  }
  //Todo 삭제
  public void deleteTodo(Long todoId, User user) {
    Todo todo = findTodoById(todoId);

    validateOwner(todo, user);

    todoRepository.delete(todo);
  }
  //본인 Todo인지 검사
  private Todo findTodoById(Long todoId) {
    return todoRepository.findById(todoId)
        .orElseThrow(() -> new IllegalArgumentException("Todo를 찾을 수 없습니다."));
  }
  public List<Todo> findTodosByMonth(User user, LocalDate startDate, LocalDate endDate) {
    return todoRepository.findByUserAndDueDateBetweenOrderByDueDateAsc(
      user,
      startDate,
      endDate
    );
  }

  private void validateOwner(Todo todo, User user) {
    if(!todo.isOwner(user)) {
      throw new IllegalArgumentException("본인의 Todo만 처리할 수 있습니다.");
    }
  }
}
