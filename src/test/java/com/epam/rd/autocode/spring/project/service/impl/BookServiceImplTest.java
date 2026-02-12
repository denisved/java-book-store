package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void getAllBooks_ShouldReturnPage() {
        Pageable pageable = Pageable.unpaged();
        Book book = new Book();
        Page<Book> bookPage = new PageImpl<>(Collections.singletonList(book));
        BookDTO bookDTO = new BookDTO();

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(null, pageable);

        assertEquals(1, result.getTotalElements());
        verify(bookRepository).findAll(pageable);
    }

    @Test
    void getAllBooks_WithSearch_ShouldReturnFilteredPage() {
        String search = "Java";
        Pageable pageable = Pageable.unpaged();
        Book book = new Book();
        Page<Book> bookPage = new PageImpl<>(Collections.singletonList(book));

        when(bookRepository.findByNameContainingIgnoreCase(search, pageable)).thenReturn(bookPage);

        bookService.getAllBooks(search, pageable);

        verify(bookRepository).findByNameContainingIgnoreCase(search, pageable);
    }

    @Test
    void getBookByName_ShouldReturnBook() {
        String name = "Book1";
        Book book = new Book();
        BookDTO bookDTO = new BookDTO();

        when(bookRepository.findByName(name)).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookByName(name);

        assertNotNull(result);
    }

    @Test
    void getBookByName_ShouldThrowException_WhenNotFound() {
        String name = "Unknown";
        when(bookRepository.findByName(name)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.getBookByName(name));
    }

    @Test
    void updateBookByName_ShouldUpdateAndReturnBook() {
        String name = "OldName";
        BookDTO updateDTO = new BookDTO();
        updateDTO.setAuthor("New Author");

        Book existingBook = new Book();
        existingBook.setName(name);

        when(bookRepository.findByName(name)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(existingBook)).thenReturn(existingBook);
        when(modelMapper.map(existingBook, BookDTO.class)).thenReturn(updateDTO);

        BookDTO result = bookService.updateBookByName(name, updateDTO);

        assertEquals("New Author", result.getAuthor());
        verify(bookRepository).save(existingBook);
    }

    @Test
    void deleteBookByName_ShouldDelete() {
        String name = "To Delete";
        Book book = new Book();
        when(bookRepository.findByName(name)).thenReturn(Optional.of(book));

        bookService.deleteBookByName(name);

        verify(bookRepository).delete(book);
    }

    @Test
    void addBook_ShouldSaveNewBook() {
        BookDTO bookDTO = new BookDTO();
        bookDTO.setName("New Book");
        Book book = new Book();

        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.empty());
        when(modelMapper.map(bookDTO, Book.class)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookDTO);

        assertNotNull(result);
        verify(bookRepository).save(book);
    }

    @Test
    void addBook_ShouldThrow_WhenExists() {
        BookDTO bookDTO = new BookDTO();
        bookDTO.setName("Existing");

        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.of(new Book()));

        assertThrows(AlreadyExistException.class, () -> bookService.addBook(bookDTO));
    }
}