package com.teten.demandlane.service.configuration;

import com.teten.demandlane.service.model.Book;
import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.model.UserRole;
import com.teten.demandlane.service.repository.BookRepository;
import com.teten.demandlane.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeBooks();
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            log.info("Initializing dummy users...");

            User admin = new User();
            admin.setName("Admin User");
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
                admin.setPassword(passwordEncoder.encode("password"));
            admin.setUserRole(UserRole.ADMIN);

            User user1 = new User();
            user1.setName("John Doe");
            user1.setUsername("johndoe");
            user1.setEmail("john@example.com");
            user1.setPassword(passwordEncoder.encode("password"));
            user1.setUserRole(UserRole.USER);

            User user2 = new User();
            user2.setName("Jane Smith");
            user2.setUsername("janesmith");
            user2.setEmail("jane@example.com");
            user2.setPassword(passwordEncoder.encode("password"));
            user2.setUserRole(UserRole.USER);

            userRepository.saveAll(Arrays.asList(admin, user1, user2));
            log.info("Dummy users created.");
        }
    }

    private void initializeBooks() {
        if (bookRepository.count() == 0) {
            log.info("Initializing dummy books...");

            Book book1 = new Book();
            book1.setTitle("The Great Gatsby");
            book1.setAuthor("F. Scott Fitzgerald");
            book1.setIsbn("978-0743273565");
            book1.setTotalCopies(5);
            book1.setAvailableCopies(5);

            Book book2 = new Book();
            book2.setTitle("1984");
            book2.setAuthor("George Orwell");
            book2.setIsbn("978-0451524935");
            book2.setTotalCopies(3);
            book2.setAvailableCopies(3);

            Book book3 = new Book();
            book3.setTitle("To Kill a Mockingbird");
            book3.setAuthor("Harper Lee");
            book3.setIsbn("978-0061120084");
            book3.setTotalCopies(4);
            book3.setAvailableCopies(4);
            
            Book book4 = new Book();
            book4.setTitle("Pride and Prejudice");
            book4.setAuthor("Jane Austen");
            book4.setIsbn("978-1503290563");
            book4.setTotalCopies(2);
            book4.setAvailableCopies(2);

            Book book5 = new Book();
            book5.setTitle("The Catcher in the Rye");
            book5.setAuthor("J.D. Salinger");
            book5.setIsbn("978-0316769488");
            book5.setTotalCopies(6);
            book5.setAvailableCopies(6);

            bookRepository.saveAll(Arrays.asList(book1, book2, book3, book4, book5));
            log.info("Dummy books created.");
        }
    }
}
