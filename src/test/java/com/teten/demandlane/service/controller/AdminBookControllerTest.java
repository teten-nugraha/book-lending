package com.teten.demandlane.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teten.demandlane.service.dto.BookRequest;
import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.repository.BookRepository;
import com.teten.demandlane.service.repository.UserRepository;
import com.teten.demandlane.service.security.jwt.JwtTokenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminBookControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private JwtTokenManager jwtTokenManager;
  @Autowired private UserRepository userRepository;
  @Autowired private BookRepository bookRepository;

  private String adminToken;
  private String userToken;

  @BeforeEach
  void setup() {
    User admin = userRepository.findByUsername("admin");
    adminToken = "Bearer " + jwtTokenManager.generateToken(admin);

    User user = userRepository.findByUsername("johndoe");
    userToken = "Bearer " + jwtTokenManager.generateToken(user);
  }

  @Test
  void adminCanCreateBook() throws Exception {
    BookRequest req = new BookRequest();
    req.setTitle("Admin Created Book");
    req.setAuthor("Author A");
    req.setIsbn("TEST-ISBN-001");
    req.setTotalCopies(7);

    mockMvc
        .perform(
            post("/api/admin/books")
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.title").value("Admin Created Book"))
        .andExpect(jsonPath("$.availableCopies").value(7));
  }

  @Test
  void normalUserForbiddenToCreateBook() throws Exception {
    BookRequest req = new BookRequest();
    req.setTitle("User Try Create");
    req.setAuthor("Author B");
    req.setIsbn("TEST-ISBN-002");
    req.setTotalCopies(3);

    mockMvc
        .perform(
            post("/api/admin/books")
                .header("Authorization", userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isForbidden());
  }

  @Test
  void adminCanListBooks() throws Exception {
    mockMvc
        .perform(get("/api/admin/books").header("Authorization", adminToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());
  }

  @Test
  void adminCanUpdateBook() throws Exception {
    // Create a book to update
    Book book = new Book();
    book.setTitle("Original Title");
    book.setAuthor("Original Author");
    book.setIsbn("ORIG-ISBN");
    book.setTotalCopies(5);
    book.setAvailableCopies(5);
    book = bookRepository.save(book);

    BookRequest updateReq = new BookRequest();
    updateReq.setTitle("Updated Title");
    updateReq.setAuthor("Updated Author");
    updateReq.setIsbn("UPDATED-ISBN");
    updateReq.setTotalCopies(10);

    mockMvc
        .perform(
            put("/api/admin/books/" + book.getId())
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReq)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Updated Title"))
        .andExpect(jsonPath("$.totalCopies").value(10));
  }

  @Test
  void adminCanDeleteBook() throws Exception {
    Book book = new Book();
    book.setTitle("To Delete");
    book.setAuthor("Author D");
    book.setIsbn("DEL-ISBN");
    book.setTotalCopies(1);
    book.setAvailableCopies(1);
    book = bookRepository.save(book);

    mockMvc
        .perform(
            delete("/api/admin/books/" + book.getId())
                .header("Authorization", adminToken))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(
            get("/api/admin/books/" + book.getId())
                .header("Authorization", adminToken))
        .andExpect(status().isNotFound());
  }

  @Test
  void adminCanGetBook() throws Exception {
    Book book = new Book();
    book.setTitle("Get Me");
    book.setAuthor("Author G");
    book.setIsbn("GET-ISBN");
    book.setTotalCopies(2);
    book.setAvailableCopies(2);
    book = bookRepository.save(book);

    mockMvc
        .perform(
            get("/api/admin/books/" + book.getId())
                .header("Authorization", adminToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Get Me"));
  }
}
