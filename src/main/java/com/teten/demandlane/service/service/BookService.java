package com.teten.demandlane.service.service;

import com.teten.demandlane.service.dto.BookDto;
import com.teten.demandlane.service.dto.BookRequest;
import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.repository.BookRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {

  private final BookRepository bookRepository;

  @Transactional
  public BookDto create(BookRequest req) {
    Book book = new Book();
    book.setTitle(req.getTitle());
    book.setAuthor(req.getAuthor());
    book.setIsbn(req.getIsbn());
    book.setTotalCopies(req.getTotalCopies());
    book.setAvailableCopies(req.getTotalCopies());
    return toDto(bookRepository.save(book));
  }

  @Transactional
  public BookDto update(Long id, BookRequest req) {
    Book book = bookRepository.findById(id).orElseThrow();
    book.setTitle(req.getTitle());
    book.setAuthor(req.getAuthor());
    book.setIsbn(req.getIsbn());
    int oldTotal = book.getTotalCopies();
    int newTotal = req.getTotalCopies();
    book.setTotalCopies(newTotal);
    int adjustedAvailable = Math.min(book.getAvailableCopies() + (newTotal - oldTotal), newTotal);
    adjustedAvailable = Math.max(adjustedAvailable, 0);
    book.setAvailableCopies(adjustedAvailable);
    return toDto(bookRepository.save(book));
  }

  @Transactional
  public void delete(Long id) {
    bookRepository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public BookDto get(Long id) {
    return toDto(bookRepository.findById(id).orElseThrow());
  }

  @Transactional(readOnly = true)
  public List<BookDto> list() {
    return bookRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
  }

  private BookDto toDto(Book b) {
    BookDto dto = new BookDto();
    dto.setId(b.getId());
    dto.setTitle(b.getTitle());
    dto.setAuthor(b.getAuthor());
    dto.setIsbn(b.getIsbn());
    dto.setTotalCopies(b.getTotalCopies());
    dto.setAvailableCopies(b.getAvailableCopies());
    return dto;
  }
}
