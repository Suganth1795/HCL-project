package com.hcl.realestate.core.functional;

import com.hcl.realestate.core.dto.SearchCriteria;
import com.hcl.realestate.core.model.Property;
import com.hcl.realestate.core.strategy.SearchStrategy;
import com.hcl.realestate.core.util.Constants;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Functional Programming engine for property filtering and transformation (Day 13).
 * Demonstrates:
 * - Built-in functional interfaces: Predicate, Function, Consumer, Supplier
 * - Predicate composition (and, or, negate)
 * - Function chaining (andThen, compose)
 * - Method references and lambda expressions replacing anonymous inner classes / if-else ladders
 */
public class FilterEngine {

    @FunctionalInterface
    public interface PropertyRule {
        boolean evaluate(Property property);

        default PropertyRule andRule(PropertyRule other) {
            return p -> this.evaluate(p) && other.evaluate(p);
        }
    }

    public static final Predicate<Property> IS_APPROVED =
            p -> p != null && Constants.STATUS_APPROVED.equalsIgnoreCase(p.getStatus());

    public static final Predicate<Property> IS_AFFORDABLE =
            p -> p != null && p.getMonthlyRent() <= 50000.0;

    public static final Supplier<SearchCriteria> DEFAULT_CRITERIA_SUPPLIER =
            () -> SearchCriteria.byCityAndPrice("Bangalore", 10000.0, 60000.0);

    public static final Function<Property, String> SUMMARY_FORMATTER =
            p -> String.format("#%d %s (%s) - INR %,.2f/mo",
                    p.getId(), p.getTitle(), p.getCity(), p.getMonthlyRent());

    public static final Function<String, String> UPPERCASE_TAG = String::toUpperCase;

    /**
     * Expresses SearchStrategy using lambda composition without anonymous classes.
     */
    public static SearchStrategy lambdaCityAndBudgetStrategy() {
        return (property, criteria) -> {
            if (property == null || criteria == null) return false;
            boolean cityOk = criteria.city() == null || criteria.city().isBlank()
                    || (property.getCity() != null && property.getCity().equalsIgnoreCase(criteria.city().trim()));
            boolean minOk = criteria.minPrice() == null || property.getMonthlyRent() >= criteria.minPrice();
            boolean maxOk = criteria.maxPrice() == null || property.getMonthlyRent() <= criteria.maxPrice();
            return cityOk && minOk && maxOk;
        };
    }

    public static Predicate<Property> byCity(String city) {
        return p -> p != null && city != null && p.getCity() != null
                && p.getCity().equalsIgnoreCase(city.trim());
    }

    public static Predicate<Property> byMaxRent(double maxRent) {
        return p -> p != null && p.getMonthlyRent() <= maxRent;
    }

    public static Predicate<Property> byMinBhk(int minBhk) {
        return p -> p != null && p.getBhk() >= minBhk;
    }

    public List<Property> filter(List<Property> properties, Predicate<Property> predicate) {
        Objects.requireNonNull(properties, "properties must not be null");
        Objects.requireNonNull(predicate, "predicate must not be null");
        return properties.stream()
                .filter(predicate)
                .toList();
    }

    public List<String> filterAndTransform(List<Property> properties,
                                           Predicate<Property> predicate,
                                           Function<Property, String> mapper) {
        return properties.stream()
                .filter(predicate)
                .map(mapper)
                .toList();
    }

    public void processMatching(List<Property> properties,
                                Predicate<Property> predicate,
                                Consumer<Property> consumer) {
        properties.stream()
                .filter(predicate)
                .forEach(consumer);
    }
}
