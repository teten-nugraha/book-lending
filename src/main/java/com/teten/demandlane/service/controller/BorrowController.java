package com.teten.demandlane.service.controller;

import com.teten.demandlane.service.dto.BorrowRequest;
import com.teten.demandlane.service.dto.BorrowResponse;
import com.teten.demandlane.service.service.BorrowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping("/borrow")
    public ResponseEntity<BorrowResponse> borrowBook(
            @RequestHeader("Authorization") String token,
            @RequestBody BorrowRequest request) {

        try {
            boolean approved = borrowService.borrowBook(
                    token,
                    request.getBookId()
            );

            if (!approved) {
                return ResponseEntity.badRequest()
                        .body(new BorrowResponse(false, "Borrowing not allowed by rules"));
            }

            return ResponseEntity.ok(
                    new BorrowResponse(true, "Book borrowed successfully")
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body(new BorrowResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/return")
    public ResponseEntity<BorrowResponse> returnBook(
            @RequestHeader("Authorization") String token,
            @RequestBody BorrowRequest request) {

        try {
            boolean success = borrowService.returnBook(
                    token,
                    request.getBookId()
            );

            return ResponseEntity.ok(
                    new BorrowResponse(true, "Book returned successfully")
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body(new BorrowResponse(false, e.getMessage()));
        }
    }
}