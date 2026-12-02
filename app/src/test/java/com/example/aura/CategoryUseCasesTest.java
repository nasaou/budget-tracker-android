package com.example.aura;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.repository.CategoryRepository;
import com.example.aura.domain.usecase.AddCategory;
import com.example.aura.domain.usecase.DeleteCategory;
import com.example.aura.domain.usecase.GetCategories;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CategoryUseCasesTest {
    private GetCategories getCategories;
    private AddCategory addCategory;
    private DeleteCategory deleteCategory;

    @Before
    public void setUp() {
        FakeCategoryRepository repository = new FakeCategoryRepository();
        getCategories = new GetCategories(repository);
        addCategory = new AddCategory(repository);
        deleteCategory = new DeleteCategory(repository);
    }

    @Test
    public void seededDefaultsAreReturnedFirst() {
        List<Category> categories = getCategories.execute();
        assertEquals(5, categories.size());
        assertEquals("Food", categories.get(0).getName());
    }

    @Test
    public void addAndDeleteCustomCategoryWorks() {
        addCategory.execute("  Health ");
        List<Category> categories = getCategories.execute();
        assertEquals(6, categories.size());
        Category added = categories.get(5);
        assertEquals("Health", added.getName());

        deleteCategory.execute(added.getId());
        assertEquals(5, getCategories.execute().size());
    }

    @Test
    public void emptyOrDuplicateCategoriesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> addCategory.execute("   "));
        assertThrows(IllegalStateException.class, () -> addCategory.execute("food"));
    }

    private static class FakeCategoryRepository implements CategoryRepository {
        private final List<Category> items = new ArrayList<>();
        private long nextId = 1L;

        FakeCategoryRepository() {
            for (Category def : Category.DEFAULTS) {
                items.add(new Category(nextId++, def.getName(), true));
            }
        }

        @Override
        public List<Category> getAll() {
            return new ArrayList<>(items);
        }

        @Override
        public boolean exists(String name) {
            for (Category c : items) {
                if (c.getName().equalsIgnoreCase(name.trim())) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public void add(String name) {
            items.add(new Category(nextId++, name.trim(), false));
        }

        @Override
        public void delete(long id) {
            items.removeIf(c -> c.getId() == id && !c.isDefault());
        }
    }
}
