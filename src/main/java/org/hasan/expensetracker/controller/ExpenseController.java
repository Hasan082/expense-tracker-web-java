package org.hasan.expensetracker.controller;



import org.hasan.expensetracker.model.Expense;
import org.hasan.expensetracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;


@Controller
public class ExpenseController {

    public ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping("/")
    public String ViewHome(Model model) {
        List<Expense> expenses = expenseService.getAllExpenses();
        BigDecimal totalExpense = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("expenses", expenses);
        return "index";
    }

    @GetMapping("/new")
    public String NewExpense(Model model) {
        Expense expense = new Expense();
        model.addAttribute("expense", expense);
        return  "add-expense";
    }

    @PostMapping("/save")
    public  String SaveExpense(ModelAndView modelAndView, Expense expense) {
        expenseService.saveExpense(expense);
        return "redirect:/";
    }

    @GetMapping("/edit-expense/{id}")
    public String  EditExpensePage(@PathVariable("id") long id, Model model) {
        Expense expense = expenseService.getExpenseById(id);
        model.addAttribute("expense", expense);
        return  "edit-expense";
    }

    @PostMapping("/update-expense/{id}")
    public String UpdateExpensePage(@PathVariable("id") long id, Model model) {
        Expense existingExpense = expenseService.getExpenseById(id);
        existingExpense.setAmount(existingExpense.getAmount());
        existingExpense.setDescription(existingExpense.getDescription());
        return  "redirect:/";
    }

    @PostMapping("/delete-expense/{id}")
    public String DeleteExpensePage(@PathVariable("id") long id, Model model) {
        expenseService.deleteExpenseById(id);
        return "redirect:/";
    }

}
