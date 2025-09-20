package com.tinasoft.todoapp.controller;

import com.tinasoft.todoapp.dto.TodoDto;
import com.tinasoft.todoapp.model.Todo;
import com.tinasoft.todoapp.model.User;
import com.tinasoft.todoapp.service.TodoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    private TodoDto toDto(Todo t) {
        return TodoDto.builder()
                .id(t.getId())
                .title(t.getTitle())
                .completed(t.isCompleted())
                .priority(t.getPriority())
                .deadline(t.getDeadline())
                .createdAt(t.getCreatedAt())
                .autoCompleted(t.isAutoCompleted())
                .build();
    }

    @GetMapping
    public ResponseEntity<?> getTodos(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<Todo> todos = todoService.findByUser(user);
        return ResponseEntity.ok(todos.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody TodoDto dto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Todo todo = Todo.builder()
                .title(dto.getTitle())
                .completed(Boolean.TRUE.equals(dto.getCompleted()))
                .priority(dto.getPriority())
                .deadline(dto.getDeadline())
                .user(user)
                .createdAt(Instant.now())
                .build();
        Todo saved = todoService.createTodoForUser(todo, user);
        return ResponseEntity.ok(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
            @RequestBody TodoDto dto,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return todoService.findById(id).map(existing -> {
            if (!existing.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            if (dto.getTitle() != null) {
                existing.setTitle(dto.getTitle());
            }
            if (dto.getCompleted() != null) {
                existing.setCompleted(dto.getCompleted());
            }
            if (dto.getPriority() != null) {
                existing.setPriority(dto.getPriority());
            }
            if (dto.getDeadline() != null) {
                existing.setDeadline(dto.getDeadline());
            }

            existing.setUpdatedAt(Instant.now());
            Todo saved = todoService.update(existing);
            return ResponseEntity.ok(toDto(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/auto-complete")
    public ResponseEntity<?> autoCompleteOverdue(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<Todo> todos = todoService.findByUser(user);

        List<Todo> updatedTodos = todos.stream()
                .filter(t -> t.getDeadline() != null
                        && t.getDeadline().isBefore(Instant.now())
                        && !t.isCompleted())
                .map(t -> {
                    t.setCompleted(true);
                    t.setAutoCompleted(true);
                    t.setUpdatedAt(Instant.now());
                    return todoService.update(t);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(updatedTodos.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return todoService.findById(id).map(existing -> {
            if (!existing.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Forbidden");
            }
            todoService.delete(id);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
