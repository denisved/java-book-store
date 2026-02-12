package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public String listBooks(
            @RequestParam(value = "search", required = false) String search,
            @PageableDefault(size = 9, sort = "name") Pageable pageable,
            Model model) {

        Page<BookDTO> bookPage = bookService.getAllBooks(search, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("page", bookPage);
        model.addAttribute("search", search);

        return "books/list";
    }

    @GetMapping("/{name}")
    public String getBookByName(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "books/detail";
    }

    // --- EMPLOYEE ONLY

    @GetMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("isEdit", false);
        addEnumsToModel(model);
        return "books/form";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String addBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                          BindingResult bindingResult,
                          Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            addEnumsToModel(model);
            return "books/form";
        }

        bookService.addBook(bookDTO);
        return "redirect:/books";
    }

    @GetMapping("/edit/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEditBookForm(@PathVariable String name, Model model) {
        BookDTO book = bookService.getBookByName(name);
        model.addAttribute("book", book);
        model.addAttribute("isEdit", true);
        addEnumsToModel(model);
        return "books/form";
    }

    @PostMapping("/edit/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateBook(@PathVariable String name,
                             @Valid @ModelAttribute("book") BookDTO bookDTO,
                             BindingResult bindingResult,
                             Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            addEnumsToModel(model);
            return "books/form";
        }

        bookService.updateBookByName(name, bookDTO);
        return "redirect:/books";
    }

    @PostMapping("/delete/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }

    private void addEnumsToModel(Model model) {
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());
    }
}