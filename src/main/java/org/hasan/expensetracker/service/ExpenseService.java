package org.hasan.expensetracker.service;


import jakarta.transaction.Transactional;
import org.hasan.expensetracker.dto.ExpenseForm;
import org.hasan.expensetracker.exception.ResourceNotFoundException;
import org.hasan.expensetracker.model.Expense;
import org.hasan.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {


    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAllByOrderByDateDescIdDesc();
    }

    @Transactional
    public Expense createExpense(ExpenseForm form) {
        Expense expense = new Expense();
        expense.setDescription(form.description());
        expense.setAmount(form.amount());
        expense.setCategory(form.category());
        expense.setDate(form.date());
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense updateExpense(Long id, ExpenseForm form) {
        Expense expense = getExpenseById(id);
        expense.setDescription(form.description());
        expense.setAmount(form.amount());
        expense.setCategory(form.category());
        expense.setDate(form.date());
        return expenseRepository.save(expense);
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense with id: " + id));
    }

    public void deleteExpenseById(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense with id: " + id);
        }
        expenseRepository.deleteById(id);
    }


}
