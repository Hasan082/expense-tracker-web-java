package org.hasan.expensetracker.controller;

import org.hasan.expensetracker.dto.ExpenseForm;
import org.hasan.expensetracker.exception.ResourceNotFoundException;
import org.hasan.expensetracker.model.Category;
import org.hasan.expensetracker.model.Expense;
import org.hasan.expensetracker.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    @Test
    void home_showsExpensesAndTotal() throws Exception {
        Expense expense = new Expense();
        expense.setDescription("Lunch");
        expense.setAmount(new BigDecimal("12.50"));
        expense.setCategory(Category.FOOD);
        expense.setDate(LocalDate.of(2026, 1, 15));
        when(expenseService.getAllExpenses()).thenReturn(List.of(expense));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("totalExpense", new BigDecimal("12.50")));
    }

    @Test
    void addPage_showsEmptyForm() throws Exception {
        mockMvc.perform(get("/add-expense"))
                .andExpect(status().isOk())
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeExists("expense"));
    }

    @Test
    void save_validForm_createsAndRedirects() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "12.50")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(expenseService).createExpense(any(ExpenseForm.class));
    }

    @Test
    void save_blankDescription_showsErrorAndDoesNotSave() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "  ")
                        .param("amount", "12.50")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(status().isOk())
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "description"));

        verify(expenseService, never()).createExpense(any());
    }

    @Test
    void save_zeroAmount_showsErrorAndDoesNotSave() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "0")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "amount"));

        verify(expenseService, never()).createExpense(any());
    }

    @Test
    void save_tooManyDecimals_showsError() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "12.345")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "amount"));
    }

    @Test
    void save_missingCategory_showsError() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "12.50")
                        .param("date", "2026-01-15"))
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "category"));

        verify(expenseService, never()).createExpense(any());
    }

    @Test
    void save_futureDate_showsError() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "12.50")
                        .param("category", "FOOD")
                        .param("date", LocalDate.now().plusDays(2).toString()))
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "date"));

        verify(expenseService, never()).createExpense(any());
    }

    @Test
    void save_missingDate_showsError() throws Exception {
        mockMvc.perform(post("/save-expense")
                        .param("description", "Lunch")
                        .param("amount", "12.50")
                        .param("category", "FOOD"))
                .andExpect(view().name("add-expense"))
                .andExpect(model().attributeHasFieldErrors("expense", "date"));
    }

    @Test
    void editPage_existingId_fillsForm() throws Exception {
        Expense expense = new Expense();
        expense.setDescription("Lunch");
        expense.setAmount(new BigDecimal("12.50"));
        expense.setCategory(Category.FOOD);
        expense.setDate(LocalDate.of(2026, 1, 15));
        when(expenseService.getExpenseById(1L)).thenReturn(expense);

        mockMvc.perform(get("/edit-expense/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-expense"))
                .andExpect(model().attribute("expense", new ExpenseForm("Lunch", new BigDecimal("12.50"), Category.FOOD, LocalDate.of(2026, 1, 15))))
                .andExpect(model().attribute("expenseId", 1L));
    }

    @Test
    void editPage_missingId_returns404() throws Exception {
        when(expenseService.getExpenseById(9999L))
                .thenThrow(new ResourceNotFoundException("Expense with id: 9999"));

        mockMvc.perform(get("/edit-expense/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_validForm_updatesAndRedirects() throws Exception {
        mockMvc.perform(post("/update-expense/1")
                        .param("description", "Dinner")
                        .param("amount", "20.00")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(expenseService).updateExpense(eq(1L), any(ExpenseForm.class));
    }

    @Test
    void update_invalidForm_showsEditPageWithId() throws Exception {
        mockMvc.perform(post("/update-expense/1")
                        .param("description", "")
                        .param("amount", "20.00")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(view().name("edit-expense"))
                .andExpect(model().attribute("expenseId", 1L))
                .andExpect(model().attributeHasFieldErrors("expense", "description"));

        verify(expenseService, never()).updateExpense(any(), any());
    }

    @Test
    void update_missingId_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Expense with id: 9999"))
                .when(expenseService).updateExpense(eq(9999L), any(ExpenseForm.class));

        mockMvc.perform(post("/update-expense/9999")
                        .param("description", "Dinner")
                        .param("amount", "20.00")
                        .param("category", "FOOD")
                        .param("date", "2026-01-15"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_redirects() throws Exception {
        mockMvc.perform(post("/delete-expense/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(expenseService).deleteExpenseById(1L);
    }

    @Test
    void delete_missingId_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Expense with id: 9999"))
                .when(expenseService).deleteExpenseById(9999L);

        mockMvc.perform(post("/delete-expense/9999"))
                .andExpect(status().isNotFound());
    }
}
