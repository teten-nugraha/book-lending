package com.teten.demandlane.service.controller;

import com.teten.demandlane.service.dto.BookDto;
import com.teten.demandlane.service.dto.BookRequest;
import com.teten.demandlane.service.service.BookService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/books")
@RequiredArgsConstructor
public class AdminBookController {

  private final BookService bookService;

  @PostMapping
  public ResponseEntity<BookDto> create(@Valid @RequestBody BookRequest req) {
    return ResponseEntity.ok(bookService.create(req));
  }

  @PutMapping("/{id}")
  public ResponseEntity<BookDto> update(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
    return ResponseEntity.ok(bookService.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    bookService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}")
  public ResponseEntity<BookDto> get(@PathVariable Long id) {
    return ResponseEntity.ok(bookService.get(id));
  }

  @GetMapping
  public ResponseEntity<List<BookDto>> list() {
    return ResponseEntity.ok(bookService.list());
  }
}
