package vn.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;
import vn.library.controller.BookController;
import vn.library.dto.BookRequest;
import vn.library.dto.BookResponse;
import vn.library.service.BookService;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookControllerTest {
    private static final String BOOK_JSON = """
            {"title":"Java","author":"An","availableCopies":2}
            """;
    private static final String IMAGE_URL = "https://res.cloudinary.com/demo/image/upload/cover.jpg";
    private BookService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(BookService.class);
        mvc = MockMvcBuilders.standaloneSetup(new BookController(service)).build();
    }

    @Test
    void createAcceptsJsonAndImageInSameRequest() throws Exception {
        var bookPart = new MockMultipartFile("book", "", "application/json",
                BOOK_JSON.getBytes(StandardCharsets.UTF_8));
        var imagePart = new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1});
        when(service.create(argThat(this::matchesBookRequest), any(MultipartFile.class)))
                .thenReturn(new BookResponse(1L, "Java", "An", 2, null, IMAGE_URL));

        mvc.perform(multipart("/api/books").file(bookPart).file(imagePart))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imageUrl").value(IMAGE_URL));
        verify(service).create(argThat(this::matchesBookRequest), any(MultipartFile.class));
    }

    @Test
    void updateAcceptsMultipartWithoutNewImage() throws Exception {
        var bookPart = new MockMultipartFile("book", "", "application/json",
                BOOK_JSON.getBytes(StandardCharsets.UTF_8));
        when(service.update(eq(1L), argThat(this::matchesBookRequest), isNull()))
                .thenReturn(new BookResponse(1L, "Java", "An", 2, null, IMAGE_URL));

        mvc.perform(multipart(HttpMethod.PUT, "/api/books/{id}", 1L).file(bookPart))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value(IMAGE_URL));
        verify(service).update(eq(1L), argThat(this::matchesBookRequest), isNull());
    }

    @Test
    void createStillAcceptsJsonBody() throws Exception {
        when(service.create(argThat(this::matchesBookRequest), isNull()))
                .thenReturn(new BookResponse(1L, "Java", "An", 2, null, null));

        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java"));
        verify(service).create(argThat(this::matchesBookRequest), isNull());
    }

    private boolean matchesBookRequest(BookRequest request) {
        return request != null
                && "Java".equals(request.getTitle())
                && "An".equals(request.getAuthor())
                && Integer.valueOf(2).equals(request.getAvailableCopies());
    }
}
