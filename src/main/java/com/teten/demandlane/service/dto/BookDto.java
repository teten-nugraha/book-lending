package com.teten.demandlane.service.dto;

import lombok.Data;

@Data
public class BookDto {
  private Long id;
  private String title;
  private String author;
  private String isbn;
  private int totalCopies;
  private int availableCopies;
}
