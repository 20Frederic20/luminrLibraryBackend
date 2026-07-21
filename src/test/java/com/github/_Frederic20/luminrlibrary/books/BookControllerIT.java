package com.github._Frederic20.luminrlibrary.books;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github._Frederic20.luminrlibrary.IntegrationTestHelper;
import com.github._Frederic20.luminrlibrary.auth.dtos.requests.LoginRequest;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.LoginResponse;
import com.github._Frederic20.luminrlibrary.authors.entities.Author;
import com.github._Frederic20.luminrlibrary.authors.repositories.AuthorRepository;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.CreateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.UpdateBookRequest;
import com.github._Frederic20.luminrlibrary.categories.entities.Category;
import com.github._Frederic20.luminrlibrary.categories.repositories.CategoryRepository;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import com.github._Frederic20.luminrlibrary.publishers.entities.Publisher;
import com.github._Frederic20.luminrlibrary.publishers.repositories.PublisherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IntegrationTestHelper testHelper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private AuthorRepository authorRepository;

    private String managerToken;
    private String userToken;

    private Category category;
    private Publisher publisher;
    private Author author;

    @BeforeEach
    void setUp() throws Exception {
        testHelper.cleanDatabase();

        // Create Roles and Accounts
        testHelper.createTestUser("manager@example.com", "Password123!", "MANAGER", true);
        testHelper.createTestUser("user@example.com", "Password123!", "USER", true);

        // Retrieve tokens
        managerToken = obtainAccessToken("manager@example.com", "Password123!");
        userToken = obtainAccessToken("user@example.com", "Password123!");

        // Set up associations
        category = categoryRepository.save(Category.builder().name("Science Fiction").description("Sci-Fi books").build());
        publisher = publisherRepository.save(Publisher.builder().name("O'Reilly").code("ORL").address("USA").build());
        author = authorRepository.save(Author.builder().firstName("Frank").lastName("Herbert").birthPlace("USA").birthDate(LocalDate.of(1920, 10, 8)).build());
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
    void testBookCrudAndFiltering() throws Exception {
        // 1. Create Book as USER -> Forbidden
        CreateBookRequest createReq = CreateBookRequest.builder()
                .title("Dune")
                .isbn("1234567890")
                .description("Epic desert saga")
                .publicationDate(LocalDate.of(1965, 8, 1))
                .quantity(10)
                .categoryId(category.getId())
                .publisherId(publisher.getId())
                .authorIds(Collections.singleton(author.getId()))
                .build();

        mockMvc.perform(post("/api/books")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isForbidden());

        // 2. Create Book as MANAGER -> Created
        MvcResult createResult = mockMvc.perform(post("/api/books")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Dune"))
                .andReturn();

        ApiResponse<?> apiResponse = objectMapper.readValue(createResult.getResponse().getContentAsString(), ApiResponse.class);
        LinkedHashMapWrapper wrapper = objectMapper.convertValue(apiResponse.getData(), LinkedHashMapWrapper.class);
        UUID bookId = UUID.fromString(wrapper.getId());

        // 3. Get Book by ID (Public)
        mockMvc.perform(get("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Dune"));

        // 4. Update Book as MANAGER -> Success
        UpdateBookRequest updateReq = UpdateBookRequest.builder()
                .title("Dune Messiah")
                .isbn("1234567890")
                .description("Epic desert saga part 2")
                .publicationDate(LocalDate.of(1969, 1, 1))
                .quantity(15)
                .categoryId(category.getId())
                .publisherId(publisher.getId())
                .authorIds(Collections.singleton(author.getId()))
                .build();

        mockMvc.perform(put("/api/books/" + bookId)
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Dune Messiah"))
                .andExpect(jsonPath("$.data.quantity").value(15));

        // 5. Test Listing and Filters Combinations (Public)
        mockMvc.perform(get("/api/books")
                        .param("title", "Messiah")
                        .param("categoryId", category.getId().toString())
                        .param("sortBy", "title")
                        .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Dune Messiah"));

        // 6. Soft Delete Book as MANAGER
        mockMvc.perform(delete("/api/books/" + bookId)
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 7. Try to retrieve soft deleted book -> Not Found
        mockMvc.perform(get("/api/books/" + bookId))
                .andExpect(status().isNotFound());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class LinkedHashMapWrapper {
        private String id;
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
    }
}
