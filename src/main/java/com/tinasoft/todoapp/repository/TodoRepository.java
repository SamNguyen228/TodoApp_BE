package com.tinasoft.todoapp.repository;

import com.tinasoft.todoapp.model.Todo;
import com.tinasoft.todoapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
  List<Todo> findByUser(User user);
}

