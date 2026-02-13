package com.teten.demandlane.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teten.demandlane.service.dto.BorrowRequest;
import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.repository.BookRepository;
import com.teten.demandlane.service.repository.UserRepository;
import com.teten.demandlane.service.security.jwt.JwtTokenManager;
import com.teten.demandlane.service.service.BorrowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BorrowControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private JwtTokenManager jwtTokenManager;
  @Autowired private UserRepository userRepository;
  @Autowired private BookRepository bookRepository;

  @MockBean
  private BorrowService borrowService; // Mocking service to test controller logic

  private String userToken;
  private Book book;

  @BeforeEach
  void setup() {
    User user = userRepository.findByUsername("johndoe");
    userToken = "Bearer " + jwtTokenManager.generateToken(user);

    book = new Book();
    book.setTitle("Test Book");
    book.setTotalCopies(5);
    book.setAvailableCopies(5);
    book = bookRepository.save(book);
  }

  @Test
  void borrowBook_Success() throws Exception {
    when(borrowService.borrowBook(any(), anyLong())).thenReturn(true);

    BorrowRequest req = new BorrowRequest();
    req.setBookId(book.getId());

    mockMvc
        .perform(
            post("/api/loans/borrow")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("Book borrowed successfully"));
  }

  @Test
  void borrowBook_Failed_ByRule() throws Exception {
    when(borrowService.borrowBook(any(), anyLong())).thenReturn(false);

    BorrowRequest req = new BorrowRequest();
    req.setBookId(book.getId());

    mockMvc
        .perform(
            post("/api/loans/borrow")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Borrowing not allowed by rules"));
  }

  @Test
  void borrowBook_Exception() throws Exception {
    when(borrowService.borrowBook(any(), anyLong())).thenThrow(new RuntimeException("Some error"));

    BorrowRequest req = new BorrowRequest();
    req.setBookId(book.getId());

    mockMvc
        .perform(
            post("/api/loans/borrow")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Some error"));
  }

  @Test
  void returnBook_Success() throws Exception {
    when(borrowService.returnBook(any(), anyLong())).thenReturn(true);

    BorrowRequest req = new BorrowRequest();
    req.setBookId(book.getId());

    mockMvc
        .perform(
            post("/api/loans/return")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("Book returned successfully"));
  }

  @Test
  void returnBook_Exception() throws Exception {
    when(borrowService.returnBook(any(), anyLong())).thenThrow(new RuntimeException("Return error"));

    BorrowRequest req = new BorrowRequest();
    req.setBookId(book.getId());

    mockMvc
        .perform(
            post("/api/loans/return")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Return error"));
  }
}
