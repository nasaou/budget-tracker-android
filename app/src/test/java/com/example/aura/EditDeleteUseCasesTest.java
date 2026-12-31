package com.example.aura;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.example.aura.domain.usecase.AddTransaction;
import com.example.aura.domain.usecase.DeleteTransaction;
import com.example.aura.domain.usecase.GetBalance;
import com.example.aura.domain.usecase.GetTransactionById;
import com.example.aura.domain.usecase.GetTransactions;
import com.example.aura.domain.usecase.UpdateTransaction;

import org.junit.Before;
import org.junit.Test;

public class EditDeleteUseCasesTest {
    private InMemoryTransactionRepository repository;
    private AddTransaction addTransaction;
    private UpdateTransaction updateTransaction;
    private DeleteTransaction deleteTransaction;
    private GetTransactionById getTransactionById;
    private GetTransactions getTransactions;
    private GetBalance getBalance;

    @Before
    public void setUp() {
        repository = new InMemoryTransactionRepository();
        addTransaction = new AddTransaction(repository);
        updateTransaction = new UpdateTransaction(repository);
        deleteTransaction = new DeleteTransaction(repository);
        getTransactionById = new GetTransactionById(repository);
        getTransactions = new GetTransactions(repository);
        getBalance = new GetBalance(repository);
    }

    @Test
    public void updateChangesTheStoredRowInsteadOfAddingOne() {
        repository.add(new Transaction(1L, 40.0, "Groceries", Category.FOOD, TransactionType.EXPENSE, 500L));

        // Same id and timestamp, new amount, label, category and type.
        updateTransaction.execute(new Transaction(
                1L, 55.5, "Weekly shop", Category.HOUSING, TransactionType.EXPENSE, 500L));

        assertEquals(1, getTransactions.execute().size());
        Transaction stored = getTransactionById.execute(1L);
        assertEquals(55.5, stored.getAmount(), 0.001);
        assertEquals("Weekly shop", stored.getLabel());
        assertEquals(Category.HOUSING, stored.getCategory());
        assertEquals(TransactionType.EXPENSE, stored.getType());
        assertEquals(500L, stored.getTimestamp());
        assertEquals(-55.5, getBalance.execute(), 0.001);
    }

    @Test
    public void updateCanTurnAnExpenseIntoIncomeAndBalanceFollows() {
        repository.add(new Transaction(1L, 100.0, "Mistake", Category.OTHER, TransactionType.EXPENSE, 100L));
        repository.add(new Transaction(2L, 30.0, "Lunch", Category.FOOD, TransactionType.EXPENSE, 200L));
        // Before: 0 - 100 - 30 = -130
        assertEquals(-130.0, getBalance.execute(), 0.001);

        updateTransaction.execute(new Transaction(1L, 100.0, "Refund", Category.OTHER, TransactionType.INCOME, 100L));

        // After: +100 - 30 = 70
        assertEquals(70.0, getBalance.execute(), 0.001);
        assertEquals(TransactionType.INCOME, getTransactionById.execute(1L).getType());
    }

    @Test
    public void updateRejectsTheSameBadInputsAsAdd() {
        repository.add(new Transaction(1L, 10.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L));

        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(1L, 0.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L)));
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(1L, -5.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L)));
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(1L, 10.0, "   ", Category.TRANSPORT, TransactionType.EXPENSE, 100L)));
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(1L, 10.0, "Bus", null, TransactionType.EXPENSE, 100L)));
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(1L, 10.0, "Bus", Category.TRANSPORT, null, 100L)));

        // Nothing above touched the stored row.
        assertEquals(10.0, getTransactionById.execute(1L).getAmount(), 0.001);
        assertEquals("Bus", getTransactionById.execute(1L).getLabel());
    }

    @Test
    public void updateRejectsARowThatWasNeverSaved() {
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(
                new Transaction(0L, 10.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L)));
        assertThrows(IllegalArgumentException.class, () -> updateTransaction.execute(null));
    }

    @Test
    public void updateOnADeletedRowIsReported() {
        repository.add(new Transaction(1L, 10.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L));
        deleteTransaction.execute(1L);

        assertThrows(IllegalStateException.class, () -> updateTransaction.execute(
                new Transaction(1L, 12.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L)));
    }

    @Test
    public void deleteRemovesTheRowAndTheBalanceDrops() {
        repository.add(new Transaction(1L, 100.0, "Salary", Category.OTHER, TransactionType.INCOME, 100L));
        repository.add(new Transaction(2L, 25.0, "Taxi", Category.TRANSPORT, TransactionType.EXPENSE, 200L));
        assertEquals(75.0, getBalance.execute(), 0.001);

        assertTrue(deleteTransaction.execute(2L));

        assertEquals(1, getTransactions.execute().size());
        assertNull(getTransactionById.execute(2L));
        assertEquals(100.0, getBalance.execute(), 0.001);
    }

    @Test
    public void deletingTheSameRowTwiceReportsTheSecondAsNotDeleted() {
        repository.add(new Transaction(1L, 10.0, "Bus", Category.TRANSPORT, TransactionType.EXPENSE, 100L));

        assertTrue(deleteTransaction.execute(1L));
        assertFalse(deleteTransaction.execute(1L));
        assertTrue(getTransactions.execute().isEmpty());
    }

    @Test
    public void deleteRejectsAnUnsavedId() {
        assertThrows(IllegalArgumentException.class, () -> deleteTransaction.execute(0L));
        assertThrows(IllegalArgumentException.class, () -> deleteTransaction.execute(-3L));
    }

    @Test
    public void getByIdReturnsNullForUnknownOrUnsavedIds() {
        assertNull(getTransactionById.execute(0L));
        assertNull(getTransactionById.execute(99L));
    }

    @Test
    public void addingStillWorksAlongsideEditing() {
        addTransaction.execute(10.0, "Coffee", Category.FOOD, TransactionType.EXPENSE);
        addTransaction.execute(20.0, "Tea", Category.FOOD, TransactionType.EXPENSE);
        assertEquals(2, getTransactions.execute().size());

        Transaction first = getTransactions.execute().get(1);
        updateTransaction.execute(new Transaction(
                first.getId(), 15.0, "Coffee", Category.FOOD, TransactionType.EXPENSE, first.getTimestamp()));

        assertEquals(2, getTransactions.execute().size());
        assertEquals(-35.0, getBalance.execute(), 0.001);
    }
}
