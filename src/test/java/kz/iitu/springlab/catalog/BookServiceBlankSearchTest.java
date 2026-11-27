package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookServiceBlankSearchTest {

    @Mock
    BookRepository repository;

    @InjectMocks
    BookService service;

    // Берёт «другой путь» через условие title == null || title.isBlank()
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankSearchReturnsTheWholeCatalogue(String title) {
        given(repository.findAll()).willReturn(List.of(
                new Book(1L, "Dune", "Herbert", 1965),
                new Book(2L, "Emma", "Austen", 1815)));

        var result = service.search(title);

        assertThat(result).hasSize(2);
        verify(repository, never()).findByTitleContainingIgnoreCase(anyString());
    }
}
