package com.teten.demandlane.service.service;

import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.model.Loan;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.repository.BookRepository;
import com.teten.demandlane.service.repository.LoanRepository;
import com.teten.demandlane.service.security.jwt.JwtTokenManager;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BookRepository bookRepo;

    @Mock
    private LoanRepository loanRepo;

    @Mock
    private JwtTokenManager jwtTokenManager;

    private MeterRegistry meterRegistry;

    private BorrowService borrowService;

    private final String borrowRuleYml = "name: \"Borrow Rule\"\n" +
            "description: \"Validate borrowing eligibility\"\n" +
            "priority: 1\n" +
            "condition: \"availableCopies > 0 && activeLoans < maxLoans && overdueLoans == 0\"\n" +
            "actions:\n" +
            "  - \"ctx.approved = true\"";

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        borrowService = new BorrowService(bookRepo, loanRepo, jwtTokenManager, meterRegistry);
        
        ReflectionTestUtils.setField(borrowService, "maxLoans", 3);
        ReflectionTestUtils.setField(borrowService, "loanDurationDays", 14);
        ReflectionTestUtils.setField(borrowService, "borrowRuleYml", borrowRuleYml);
    }

    @Test
    void returnBook_Success() {
        String token = "Bearer token";
        Long bookId = 1L;
        User user = new User();
        user.setId(100L);
        user.setUsername("testuser");

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setUserId(user.getId());
        loan.setBookId(bookId);

        Book book = new Book();
        book.setId(bookId);
        book.setAvailableCopies(5);

        when(jwtTokenManager.getUserFromAuthorizationHeader(token)).thenReturn(user);
        when(loanRepo.findByUserIdAndBookIdAndReturnedAtIsNull(user.getId(), bookId)).thenReturn(List.of(loan));
        when(bookRepo.findById(bookId)).thenReturn(Optional.of(book));

        boolean result = borrowService.returnBook(token, bookId);

        assertTrue(result);
        assertNotNull(loan.getReturnedAt());
        assertEquals(6, book.getAvailableCopies());
        verify(loanRepo).save(loan);
        verify(bookRepo).save(book);
        
        assertEquals(1.0, meterRegistry.get("library.return.success").counter().count());
    }

    @Test
    void returnBook_NoActiveLoan() {
        String token = "Bearer token";
        Long bookId = 1L;
        User user = new User();
        user.setId(100L);
        user.setUsername("testuser");

        when(jwtTokenManager.getUserFromAuthorizationHeader(token)).thenReturn(user);
        when(loanRepo.findByUserIdAndBookIdAndReturnedAtIsNull(user.getId(), bookId)).thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> borrowService.returnBook(token, bookId));
        assertEquals(1.0, meterRegistry.get("library.return.failed").counter().count());
    }

    @Test
    void borrowBook_Success() throws Exception {
        String token = "Bearer token";
        Long bookId = 1L;
        User user = new User();
        user.setId(100L);
        user.setUsername("testuser");

        Book book = new Book();
        book.setId(bookId);
        book.setAvailableCopies(1);

        when(jwtTokenManager.getUserFromAuthorizationHeader(token)).thenReturn(user);
        when(bookRepo.findById(bookId)).thenReturn(Optional.of(book));
        when(loanRepo.findByUserId(user.getId())).thenReturn(Collections.emptyList());

        boolean result = borrowService.borrowBook(token, bookId);

        assertTrue(result);
        assertEquals(0, book.getAvailableCopies());
        verify(loanRepo).save(any(Loan.class));
        verify(bookRepo).save(book);
        assertEquals(1.0, meterRegistry.get("library.borrow.success").counter().count());
    }

    @Test
    void borrowBook_DeniedByRule_MaxLoansExceeded() throws Exception {
        String token = "Bearer token";
        Long bookId = 1L;
        User user = new User();
        user.setId(100L);
        user.setUsername("testuser");

        Book book = new Book();
        book.setId(bookId);
        book.setAvailableCopies(5);

        List<Loan> activeLoans = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Loan loan = new Loan();
            loan.setReturnedAt(null); // Active
            loan.setDueDate(LocalDateTime.now().plusDays(1)); // Future due date
            activeLoans.add(loan);
        }

        when(jwtTokenManager.getUserFromAuthorizationHeader(token)).thenReturn(user);
        when(bookRepo.findById(bookId)).thenReturn(Optional.of(book));
        when(loanRepo.findByUserId(user.getId())).thenReturn(activeLoans);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrowBook(token, bookId));
        
        verify(loanRepo, never()).save(any(Loan.class));
        assertEquals(1.0, meterRegistry.get("library.borrow.failed").counter().count());
    }

    @Test
    void borrowBook_DeniedByRule_NoAvailableCopies() throws Exception {
        String token = "Bearer token";
        Long bookId = 1L;
        User user = new User();
        user.setId(100L);
        user.setUsername("testuser");

        Book book = new Book();
        book.setId(bookId);
        book.setAvailableCopies(0); // No copies

        when(jwtTokenManager.getUserFromAuthorizationHeader(token)).thenReturn(user);
        when(bookRepo.findById(bookId)).thenReturn(Optional.of(book));
        when(loanRepo.findByUserId(user.getId())).thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrowBook(token, bookId));

        verify(loanRepo, never()).save(any(Loan.class));
        assertEquals(1.0, meterRegistry.get("library.borrow.failed").counter().count());
    }
}
