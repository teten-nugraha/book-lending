package com.teten.demandlane.service.service;

import com.teten.demandlane.service.configuration.BorrowContext;
import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.model.Loan;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.repository.BookRepository;
import com.teten.demandlane.service.repository.LoanRepository;
import com.teten.demandlane.service.security.jwt.JwtTokenManager;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.mvel.MVELRuleFactory;
import org.jeasy.rules.support.reader.RuleDefinitionReader;
import org.jeasy.rules.support.reader.YamlRuleDefinitionReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class BorrowService {

    private final BookRepository bookRepo;
    private final LoanRepository loanRepo;
    private final JwtTokenManager jwtTokenManager;
    private final Counter borrowSuccessCounter;
    private final Counter borrowFailedCounter;
    private final Counter returnSuccessCounter;
    private final Counter returnFailedCounter;

    @Value("${library.rules.maxLoans}")
    private int maxLoans;

    @Value("${library.rules.loanDurationDays}")
    private int loanDurationDays;

    @Value("${library.rules.borrow-rule}")
    private String borrowRuleYml;

    public BorrowService(BookRepository bookRepo, LoanRepository loanRepo, JwtTokenManager jwtTokenManager, MeterRegistry meterRegistry) {
        this.bookRepo = bookRepo;
        this.loanRepo = loanRepo;
        this.jwtTokenManager = jwtTokenManager;

        this.borrowSuccessCounter = Counter.builder("library.borrow.success")
                .description("Number of successful book borrows")
                .register(meterRegistry);
        
        this.borrowFailedCounter = Counter.builder("library.borrow.failed")
                .description("Number of failed book borrows")
                .register(meterRegistry);

        this.returnSuccessCounter = Counter.builder("library.return.success")
                .description("Number of successful book returns")
                .register(meterRegistry);

        this.returnFailedCounter = Counter.builder("library.return.failed")
                .description("Number of failed book returns")
                .register(meterRegistry);
    }

    public boolean returnBook(String authorizationHeader, Long bookId) {
        try {
            User currentUser = jwtTokenManager.getUserFromAuthorizationHeader(authorizationHeader);
            log.info("Processing return for User: {} (ID: {}) and Book ID: {}", currentUser.getUsername(), currentUser.getId(), bookId);
            
            // Find active loan for this user and book
            List<Loan> activeLoans = loanRepo.findByUserIdAndBookIdAndReturnedAtIsNull(currentUser.getId(), bookId);
            
            if (activeLoans.isEmpty()) {
                log.warn("No active loan found for User ID: {} and Book ID: {}", currentUser.getId(), bookId);
                throw new IllegalArgumentException("No active loan found for this book and user");
            }
            
            // Assume returning the first match if multiple exist (though ideally should be unique)
            Loan loanToReturn = activeLoans.get(0);
            loanToReturn.setReturnedAt(LocalDateTime.now());
            loanRepo.save(loanToReturn);
            log.info("Loan returned successfully. Loan ID: {}", loanToReturn.getId());
            
            // Increment available copies
            Book book = bookRepo.findById(bookId).orElseThrow();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepo.save(book);
            log.info("Book available copies updated. Book ID: {}, New Copies: {}", bookId, book.getAvailableCopies());
            
            returnSuccessCounter.increment();
            return true;
        } catch (Exception e) {
            returnFailedCounter.increment();
            throw e;
        }
    }

    public boolean borrowBook(String authorizationHeader, Long bookId) throws Exception {

        try {
            User currentUser = jwtTokenManager.getUserFromAuthorizationHeader(authorizationHeader);
            log.info("Processing borrow request for User: {} (ID: {}) and Book ID: {}", currentUser.getUsername(), currentUser.getId(), bookId);

            Book book = bookRepo.findById(bookId)
                    .orElseThrow();

            List<Loan> loans = loanRepo.findByUserId(currentUser.getId());

            long activeLoans = loans.stream()
                    .filter(Loan::isActive)
                    .count();

            long overdueLoans = loans.stream()
                    .filter(Loan::isOverdue)
                    .count();

            boolean isApproved = false;
            BorrowContext ctx = new BorrowContext();
            ctx.availableCopies = book.getAvailableCopies();
            ctx.activeLoans = (int) activeLoans;
            ctx.overdueLoans = (int) overdueLoans;
            ctx.maxLoans = maxLoans;
            ctx.approved = isApproved;

            // Load rule
            RuleDefinitionReader reader = new YamlRuleDefinitionReader();
            MVELRuleFactory factory = new MVELRuleFactory(reader);

            Rules rules = factory.createRules(new StringReader(borrowRuleYml));

            Facts facts = new Facts();
            facts.put("availableCopies", ctx.availableCopies);
            facts.put("activeLoans", ctx.activeLoans);
            facts.put("overdueLoans", ctx.overdueLoans);
            facts.put("maxLoans", ctx.maxLoans);
            facts.put("ctx", ctx);

            RulesEngine engine = new DefaultRulesEngine();
            engine.fire(rules, facts);

            // Debugging logs
            log.info("Rule Execution Result:");
            log.info("Available Copies: {}", Optional.ofNullable(facts.get("availableCopies")));
            log.info("Active Loans: {}", Optional.ofNullable(facts.get("activeLoans")));
            log.info("Overdue Loans: {}", Optional.ofNullable(facts.get("overdueLoans")));
            log.info("Max Loans: {}", Optional.ofNullable(facts.get("maxLoans")));
            log.info("Approved (from context): {}", ctx.approved);

            if (!ctx.approved) {
                log.warn("Borrow request denied by rules for User ID: {}", currentUser.getId());
                throw new IllegalArgumentException("Borrowing not allowed by rules");
            }

            // Create loan
            Loan loan = new Loan();
            loan.setBookId(bookId);
            loan.setUserId(currentUser.getId());
            loan.isActive();
            loan.setBorrowedAt(LocalDateTime.now());
            loan.setDueDate(LocalDateTime.now().plusDays(loanDurationDays));

            loanRepo.save(loan);
            log.info("Loan created successfully. Loan ID: {}, Due Date: {}", loan.getId(), loan.getDueDate());

            // Update book
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepo.save(book);
            log.info("Book available copies updated. Book ID: {}, Remaining Copies: {}", bookId, book.getAvailableCopies());

            borrowSuccessCounter.increment();
            return true;

        } catch (Exception e) {
            borrowFailedCounter.increment();
            throw e;
        }
    }
}
