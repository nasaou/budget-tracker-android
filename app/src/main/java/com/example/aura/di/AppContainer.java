package com.example.aura.di;

import android.content.Context;

import com.example.aura.data.local.AppDatabase;
import com.example.aura.data.local.CategoryDao;
import com.example.aura.data.local.SessionStorage;
import com.example.aura.data.local.TransactionDao;
import com.example.aura.data.repository.CategoryRepositoryImpl;
import com.example.aura.data.repository.SessionRepositoryImpl;
import com.example.aura.data.repository.TransactionRepositoryImpl;
import com.example.aura.domain.repository.CategoryRepository;
import com.example.aura.domain.repository.SessionRepository;
import com.example.aura.domain.repository.TransactionRepository;
import com.example.aura.domain.usecase.AddCategory;
import com.example.aura.domain.usecase.AddTransaction;
import com.example.aura.domain.usecase.DeleteCategory;
import com.example.aura.domain.usecase.DeleteTransaction;
import com.example.aura.domain.usecase.GetBalance;
import com.example.aura.domain.usecase.GetCategories;
import com.example.aura.domain.usecase.GetCategoryTotals;
import com.example.aura.domain.usecase.GetTransactionById;
import com.example.aura.domain.usecase.GetTransactions;
import com.example.aura.domain.usecase.IsLoggedIn;
import com.example.aura.domain.usecase.Login;
import com.example.aura.domain.usecase.Logout;
import com.example.aura.domain.usecase.UpdateTransaction;

public class AppContainer {
    public final AddTransaction addTransaction;
    public final UpdateTransaction updateTransaction;
    public final DeleteTransaction deleteTransaction;
    public final GetTransactionById getTransactionById;
    public final GetTransactions getTransactions;
    public final GetBalance getBalance;
    public final GetCategoryTotals getCategoryTotals;
    public final GetCategories getCategories;
    public final AddCategory addCategory;
    public final DeleteCategory deleteCategory;
    public final Login login;
    public final Logout logout;
    public final IsLoggedIn isLoggedIn;

    public AppContainer(Context context) {
        AppDatabase database = new AppDatabase(context);
        TransactionDao transactionDao = new TransactionDao(database);
        CategoryDao categoryDao = new CategoryDao(database);
        SessionStorage sessionStorage = new SessionStorage(context);

        TransactionRepository transactionRepository = new TransactionRepositoryImpl(transactionDao);
        CategoryRepository categoryRepository = new CategoryRepositoryImpl(categoryDao);
        SessionRepository sessionRepository = new SessionRepositoryImpl(sessionStorage);

        this.addTransaction = new AddTransaction(transactionRepository);
        this.updateTransaction = new UpdateTransaction(transactionRepository);
        this.deleteTransaction = new DeleteTransaction(transactionRepository);
        this.getTransactionById = new GetTransactionById(transactionRepository);
        this.getTransactions = new GetTransactions(transactionRepository);
        this.getBalance = new GetBalance(transactionRepository);
        this.getCategoryTotals = new GetCategoryTotals(transactionRepository);
        this.getCategories = new GetCategories(categoryRepository);
        this.addCategory = new AddCategory(categoryRepository);
        this.deleteCategory = new DeleteCategory(categoryRepository);
        this.login = new Login(sessionRepository);
        this.logout = new Logout(sessionRepository);
        this.isLoggedIn = new IsLoggedIn(sessionRepository);
    }
}
