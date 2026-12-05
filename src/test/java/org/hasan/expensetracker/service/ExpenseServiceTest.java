package org.hasan.expensetracker.service;

import org.hasan.expensetracker.dto.ExpenseForm;
import org.hasan.expensetracker.exception.ResourceNotFoundException;
import org.hasan.expensetracker.model.Category;
import org.hasan.expensetracker.model.Expense;
import org.hasan.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void createExpense_mapsFormToEntityAndSaves() {
        expenseService.createExpense(new ExpenseForm("Lunch", new BigDecimal("12.50"), Category.FOOD, LocalDate.of(2026, 1, 15)));

        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        verify(expenseRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription()).isEqualTo("Lunch");
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo("12.50");
        assertThat(captor.getValue().getCategory()).isEqualTo(Category.FOOD);
        assertThat(captor.getValue().getDate()).isEqualTo(LocalDate.of(2026, 1, 15));
    }

    @Test
    void updateExpense_changesExistingEntityInsteadOfCreatingNew() {
        Expense existing = new Expense();
        existing.setDescription("Old");
        existing.setAmount(new BigDecimal("1.00"));
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));

        expenseService.updateExpense(1L, new ExpenseForm("New", new BigDecimal("2.00"), Category.TRANSPORT, LocalDate.of(2026, 2, 1)));

        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        verify(expenseRepository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(existing);
        assertThat(existing.getDescription()).isEqualTo("New");
        assertThat(existing.getAmount()).isEqualByComparingTo("2.00");
        assertThat(existing.getCategory()).isEqualTo(Category.TRANSPORT);
        assertThat(existing.getDate()).isEqualTo(LocalDate.of(2026, 2, 1));
    }

    @Test
    void updateExpense_missingId_throwsAndDoesNotSave() {
        when(expenseRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.updateExpense(9999L, new ExpenseForm("x", BigDecimal.ONE, Category.OTHER, LocalDate.of(2026, 1, 1))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void getExpenseById_missing_throws() {
        when(expenseRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getExpenseById(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("5");
    }

    @Test
    void deleteExpenseById_missing_throwsAndDoesNotDelete() {
        when(expenseRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> expenseService.deleteExpenseById(5L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(expenseRepository, never()).deleteById(any());
    }

    @Test
    void deleteExpenseById_existing_deletes() {
        when(expenseRepository.existsById(5L)).thenReturn(true);

        expenseService.deleteExpenseById(5L);

        verify(expenseRepository).deleteById(5L);
    }
}
