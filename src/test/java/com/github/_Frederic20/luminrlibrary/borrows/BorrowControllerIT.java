package com.github._Frederic20.luminrlibrary.borrows;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github._Frederic20.luminrlibrary.IntegrationTestHelper;
import com.github._Frederic20.luminrlibrary.auth.dtos.requests.LoginRequest;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.LoginResponse;
import com.github._Frederic20.luminrlibrary.books.entities.Book;
import com.github._Frederic20.luminrlibrary.books.repositories.BookRepository;
import com.github._Frederic20.luminrlibrary.borrows.dtos.requests.BorrowBookRequest;
import com.github._Frederic20.luminrlibrary.borrows.entities.Borrow;
import com.github._Frederic20.luminrlibrary.borrows.repositories.BorrowRepository;
import com.github._Frederic20.luminrlibrary.categories.entities.Category;
import com.github._Frederic20.luminrlibrary.categories.repositories.CategoryRepository;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import com.github._Frederic20.luminrlibrary.publishers.entities.Publisher;
import com.github._Frederic20.luminrlibrary.publishers.repositories.PublisherRepository;
import com.github._Frederic20.luminrlibrary.users.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BorrowControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IntegrationTestHelper testHelper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private BorrowRepository borrowRepository;

    private String userToken;
    private Book book;

    @BeforeEach
    void setUp() throws Exception {
        testHelper.cleanDatabase();

        // Create user
        testHelper.createTestUser("user@example.com", "Password123!", "USER", true);
        userToken = obtainAccessToken("user@example.com", "Password123!");

        // Create associations and 1 Book with stock quantity 1
        Category cat = categoryRepository.save(Category.builder().name("Science").description("Science books").build());
        Publisher pub = publisherRepository.save(Publisher.builder().name("Pearson").code("PRN").address("UK").build());

        book = bookRepository.save(Book.builder()
                .title("Physics 101")
                .isbn("9876543210")
                .description("Introductory physics")
                .publicationDate(LocalDate.of(2020, 1, 1))
                .quantity(1)
                .availableQuantity(1)
                .category(cat)
                .publisher(pub)
                .build());
    }

    private String obtainAccessToken(String email, String password) throws Exception {
        LoginRequest req = LoginRequest.builder().email(email).password(password).build();
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResponse = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        LoginResponse lr = objectMapper.convertValue(apiResponse.getData(), LoginResponse.class);
        return lr.getAccessToken();
    }

    @Test
    void testBorrowAndReturnWorkflows() throws Exception {
        // 1. Borrow book
        BorrowBookRequest borrowReq = BorrowBookRequest.builder()
                .bookId(book.getId())
                .build();

        MvcResult borrowResult = mockMvc.perform(post("/api/borrows")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.book.title").value("Physics 101"))
                .andExpect(jsonPath("$.data.status").value("BORROWED"))
                .andReturn();

        ApiResponse<?> apiResponse = objectMapper.readValue(borrowResult.getResponse().getContentAsString(), ApiResponse.class);
        LinkedHashMapWrapper wrapper = objectMapper.convertValue(apiResponse.getData(), LinkedHashMapWrapper.class);
        UUID borrowId = UUID.fromString(wrapper.getId());

        // 1.b The book is due exactly three weeks after the borrow date
        Borrow persisted = borrowRepository.findById(borrowId).orElseThrow();
        assertThat(persisted.getExpectedReturnDate()).isEqualTo(persisted.getBorrowDate().plusWeeks(3));
        assertThat(persisted.getReturnedAt()).isNull();

        // 2. Try to borrow again when availableQuantity is 0 -> BadRequest
        mockMvc.perform(post("/api/borrows")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Get My Borrows
        mockMvc.perform(get("/api/borrows/my")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(borrowId.toString()));

        // 4. Return book
        mockMvc.perform(post("/api/borrows/" + borrowId + "/return")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("RETURNED"))
                .andExpect(jsonPath("$.data.returnedAt").isNotEmpty());

        // 4.b The exact moment of the return is stored
        Borrow returned = borrowRepository.findById(borrowId).orElseThrow();
        assertThat(returned.getReturnedAt()).isNotNull();
        assertThat(returned.getReturnedAt()).isAfterOrEqualTo(returned.getBorrowDate());

        // 5. Try to return again -> BadRequest
        mockMvc.perform(post("/api/borrows/" + borrowId + "/return")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAdminCanBorrowOnBehalfOfMember() throws Exception {
        User member = testHelper.createTestUser("member@example.com", "Password123!", "USER", true);
        testHelper.createTestUser("admin@example.com", "Password123!", "ADMIN", true);
        String adminToken = obtainAccessToken("admin@example.com", "Password123!");

        BorrowBookRequest borrowReq = BorrowBookRequest.builder()
                .bookId(book.getId())
                .userId(member.getId())
                .build();

        // 1. The admin lends the book to the member
        mockMvc.perform(post("/api/borrows")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.user.email").value("member@example.com"))
                .andExpect(jsonPath("$.data.status").value("BORROWED"));

        // 2. The borrow belongs to the member, not to the admin
        mockMvc.perform(get("/api/borrows/my")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty());
    }

    @Test
    void testMemberCannotBorrowOnBehalfOfAnotherUser() throws Exception {
        User other = testHelper.createTestUser("other@example.com", "Password123!", "USER", true);

        BorrowBookRequest borrowReq = BorrowBookRequest.builder()
                .bookId(book.getId())
                .userId(other.getId())
                .build();

        mockMvc.perform(post("/api/borrows")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowReq)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class LinkedHashMapWrapper {
        private String id;
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
    }
}
