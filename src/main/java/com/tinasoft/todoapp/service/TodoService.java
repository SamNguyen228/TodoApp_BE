package com.tinasoft.todoapp.service;

import com.tinasoft.todoapp.model.Todo;
import com.tinasoft.todoapp.model.User;
import com.tinasoft.todoapp.repository.TodoRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
  private final TodoRepository todoRepository;

  public TodoService(TodoRepository todoRepository) {
    this.todoRepository = todoRepository;
  }

  public List<Todo> findByUser(User user) {
    return todoRepository.findByUser(user);
  }

  public Todo createTodoForUser(Todo todo, User user) {
    todo.setUser(user);
    todo.setCreatedAt(Instant.now());
    todo.setUpdatedAt(Instant.now());
    return todoRepository.save(todo);
  }

  public Optional<Todo> findById(Long id) {
    return todoRepository.findById(id);
  }

  public Todo update(Todo todo) {
    todo.setUpdatedAt(Instant.now());
    return todoRepository.save(todo);
  }

  public void delete(Long id) {
    todoRepository.deleteById(id);
  }
}

