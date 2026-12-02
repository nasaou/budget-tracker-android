package com.example.aura.domain.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Category {
    public static final Category FOOD = new Category(0L, "Food", true);
    public static final Category TRANSPORT = new Category(0L, "Transport", true);
    public static final Category HOUSING = new Category(0L, "Housing", true);
    public static final Category LEISURE = new Category(0L, "Leisure", true);
    public static final Category OTHER = new Category(0L, "Other", true);

    public static final List<Category> DEFAULTS = Collections.unmodifiableList(Arrays.asList(
            FOOD, TRANSPORT, HOUSING, LEISURE, OTHER
    ));

    private final long id;
    private final String name;
    private final boolean isDefault;

    public Category(long id, String name, boolean isDefault) {
        this.id = id;
        this.name = name == null ? "" : name.trim();
        this.isDefault = isDefault;
    }

    public Category(String name) {
        this(0L, name, false);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return name;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public static Category fromStoredValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return OTHER;
        }
        String trimmed = value.trim();
        for (Category def : DEFAULTS) {
            if (def.name.equalsIgnoreCase(trimmed)) {
                return def;
            }
        }
        return new Category(0L, trimmed, false);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Category)) {
            return false;
        }
        Category category = (Category) o;
        return name.toLowerCase(Locale.ROOT).equals(category.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(Locale.ROOT));
    }
}
