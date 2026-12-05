package org.hasan.expensetracker.controller;


import jakarta.validation.Valid;
import org.hasan.expensetracker.dto.ExpenseForm;
import org.hasan.expensetracker.model.Category;
import org.hasan.expensetracker.model.Expense;
import org.hasan.expensetracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Controller
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();
    }

    @GetMapping("/")
    public String viewHome(Model model) {
        List<Expense> expenses = expenseService.getAllExpenses();
        BigDecimal totalExpense = expenses.stream()
                .map(e -> e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("expenses", expenses);
        return "index";
    }

    @GetMapping("/add-expense")
    public String newExpense(Model model) {
        model.addAttribute("expense", new ExpenseForm(null, null, null, LocalDate.now()));
        return "add-expense";
    }

    @PostMapping("/save-expense")
    public String saveExpense(@Valid @ModelAttribute("expense") ExpenseForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "add-expense";
        }
        expenseService.createExpense(form);
        return "redirect:/";
    }

    @GetMapping("/edit-expense/{id}")
    public String editExpensePage(@PathVariable("id") long id, Model model) {
        Expense expense = expenseService.getExpenseById(id);
        model.addAttribute("expense", new ExpenseForm(expense.getDescription(), expense.getAmount(),
                expense.getCategory(), expense.getDate()));
        model.addAttribute("expenseId", id);
        return "edit-expense";
    }

    @PostMapping("/update-expense/{id}")
    public String updateExpensePage(
            @PathVariable("id")
            Long id,
            @Valid
            @ModelAttribute("expense")
            ExpenseForm form,
            BindingResult result,
            Model model
    ) {
        if  (result.hasErrors()) {
            model.addAttribute("expenseId", id);
            return "edit-expense";
        }
        expenseService.updateExpense(id, form);
        return "redirect:/";
    }

    @PostMapping("/delete-expense/{id}")
    public String deleteExpensePage(@PathVariable("id") Long id) {
        expenseService.deleteExpenseById(id);
        return "redirect:/";
    }

}
