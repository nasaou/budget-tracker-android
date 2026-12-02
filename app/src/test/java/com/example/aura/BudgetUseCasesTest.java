package com.example.aura;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.example.aura.domain.repository.TransactionRepository;
import com.example.aura.domain.usecase.AddTransaction;
import com.example.aura.domain.usecase.GetBalance;
import com.example.aura.domain.usecase.GetCategoryTotals;
import com.example.aura.domain.usecase.GetTransactions;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BudgetUseCasesTest {
    private FakeTransactionRepository repository;
    private AddTransaction addTransaction;
    private GetTransactions getTransactions;
    private GetBalance getBalance;
    private GetCategoryTotals getCategoryTotals;

    @Before
    public void setUp() {
        repository = new FakeTransactionRepository();
        addTransaction = new AddTransaction(repository);
        getTransactions = new GetTransactions(repository);
        getBalance = new GetBalance(repository);
        getCategoryTotals = new GetCategoryTotals(repository);
    }

    @Test
    public void emptyRepositoryReturnsZeroBalanceAndEmptySummary() {
        assertEquals(0.0, getBalance.execute(), 0.001);
        assertTrue(getTransactions.execute().isEmpty());
        assertTrue(getTransactions.executeRecent(5).isEmpty());
        assertTrue(getCategoryTotals.execute().isEmpty());
    }

    @Test
    public void balanceRecentAndCategoryTotalsMatchHandComputedSet() {
        // Income: 1000.00 + 250.00 = 1250.00
        // Expenses: Food (42.50 + 17.50 = 60.00), Transport (15.00), Housing (500.00) = 575.00
        // Expected balance: 1250.00 - 575.00 = 675.00
        repository.add(new Transaction(1L, 1000.0, "Salary", Category.OTHER, TransactionType.INCOME, 100L));
        repository.add(new Transaction(2L, 42.50, "Groceries", Category.FOOD, TransactionType.EXPENSE, 200L));
        repository.add(new Transaction(3L, 15.0, "Bus pass", Category.TRANSPORT, TransactionType.EXPENSE, 300L));
        repository.add(new Transaction(4L, 250.0, "Freelance", Category.OTHER, TransactionType.INCOME, 400L));
        repository.add(new Transaction(5L, 500.0, "Rent", Category.HOUSING, TransactionType.EXPENSE, 500L));
        repository.add(new Transaction(6L, 17.50, "Lunch", Category.FOOD, TransactionType.EXPENSE, 600L));

        assertEquals(675.0, getBalance.execute(), 0.001);

        List<Transaction> list = getTransactions.execute();
        assertEquals(6, list.size());
        assertEquals("Lunch", list.get(0).getLabel());
        assertEquals("Salary", list.get(5).getLabel());

        List<Transaction> recent = getTransactions.executeRecent(5);
        assertEquals(5, recent.size());
        assertEquals("Lunch", recent.get(0).getLabel());
        assertEquals("Groceries", recent.get(4).getLabel());

        Map<Category, Double> totals = getCategoryTotals.execute();
        assertEquals(3, totals.size());
        Double foodTotal = totals.get(Category.FOOD);
        Double transportTotal = totals.get(Category.TRANSPORT);
        Double housingTotal = totals.get(Category.HOUSING);
        assertNotNull(foodTotal);
        assertNotNull(transportTotal);
        assertNotNull(housingTotal);
        assertEquals(60.0, foodTotal, 0.001);
        assertEquals(15.0, transportTotal, 0.001);
        assertEquals(500.0, housingTotal, 0.001);
    }

    @Test
    public void invalidTransactionInputsAreRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                addTransaction.execute(0.0, "Zero", Category.FOOD, TransactionType.EXPENSE));
        assertThrows(IllegalArgumentException.class, () ->
                addTransaction.execute(-10.0, "Negative", Category.FOOD, TransactionType.EXPENSE));
        assertThrows(IllegalArgumentException.class, () ->
                addTransaction.execute(10.0, "   ", Category.FOOD, TransactionType.EXPENSE));
    }

    private static class FakeTransactionRepository implements TransactionRepository {
        private final List<Transaction> items = new ArrayList<>();
        private long nextId = 1L;

        @Override
        public void add(Transaction transaction) {
            items.add(new Transaction(
                    transaction.getId() == 0L ? nextId++ : transaction.getId(),
                    transaction.getAmount(),
                    transaction.getLabel(),
                    transaction.getCategory(),
                    transaction.getType(),
                    transaction.getTimestamp()
            ));
        }

        @Override
        public List<Transaction> getAll() {
            return new ArrayList<>(items);
        }
    }
}
