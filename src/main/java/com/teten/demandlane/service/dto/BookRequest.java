package com.teten.demandlane.service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookRequest {
  @NotBlank
  private String title;

  @NotBlank
  private String author;

  @NotBlank
  private String isbn;

  @Min(0)
  private int totalCopies;
}
