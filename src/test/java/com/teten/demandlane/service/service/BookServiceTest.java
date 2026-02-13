package com.teten.demandlane.service.service;

import com.teten.demandlane.service.dto.BookDto;
import com.teten.demandlane.service.dto.BookRequest;
import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private BookRequest bookRequest;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890");
        book.setTotalCopies(10);
        book.setAvailableCopies(10);

        bookRequest = new BookRequest();
        bookRequest.setTitle("Test Book");
        bookRequest.setAuthor("Test Author");
        bookRequest.setIsbn("1234567890");
        bookRequest.setTotalCopies(10);
    }

    @Test
    void create_Success() {
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookDto result = bookService.create(bookRequest);

        assertNotNull(result);
        assertEquals(book.getTitle(), result.getTitle());
        assertEquals(book.getAuthor(), result.getAuthor());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void update_Success() {
        BookRequest updateRequest = new BookRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setAuthor("Updated Author");
        updateRequest.setIsbn("0987654321");
        updateRequest.setTotalCopies(15);

        Book updatedBook = new Book();
        updatedBook.setId(1L);
        updatedBook.setTitle("Updated Title");
        updatedBook.setAuthor("Updated Author");
        updatedBook.setIsbn("0987654321");
        updatedBook.setTotalCopies(15);
        updatedBook.setAvailableCopies(15);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        BookDto result = bookService.update(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
        assertEquals(15, result.getTotalCopies());
        verify(bookRepository).findById(1L);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void delete_Success() {
        doNothing().when(bookRepository).deleteById(1L);

        bookService.delete(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void get_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookDto result = bookService.get(1L);

        assertNotNull(result);
        assertEquals(book.getId(), result.getId());
        verify(bookRepository).findById(1L);
    }

    @Test
    void list_Success() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.list();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookRepository).findAll();
    }
}
