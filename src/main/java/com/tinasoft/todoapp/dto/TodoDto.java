package com.tinasoft.todoapp.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class TodoDto {
  private Long id;
  private String title;
  private Boolean completed;
  private Boolean autoCompleted;
  private String priority;
  private Instant deadline;
  private Instant createdAt;
}


