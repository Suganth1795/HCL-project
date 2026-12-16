package com.hcl.realestate.core.functional;

import com.hcl.realestate.core.dto.SearchCriteria;
import com.hcl.realestate.core.model.Property;
import com.hcl.realestate.core.strategy.SearchStrategy;
import com.hcl.realestate.core.util.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 13: Functional Programming (FilterEngine) Tests")
class FilterEngineTest {

    private final FilterEngine engine = new FilterEngine();

    private List<Property> sampleProperties() {
        return List.of(
                new Property(1L, 10L, "Budget Studio", "Desc", "STUDIO", "Bangalore", "Whitefield", 1, 18000.0, 36000.0, Constants.STATUS_APPROVED),
                new Property(2L, 10L, "Luxury Villa", "Desc", "VILLA", "Bangalore", "Indiranagar", 4, 95000.0, 200000.0, Constants.STATUS_APPROVED),
                new Property(3L, 11L, "Sea View 2BHK", "Desc", "APARTMENT", "Chennai", "ECR", 2, 35000.0, 70000.0, Constants.STATUS_APPROVED),
                new Property(4L, 11L, "Draft Flat", "Desc", "APARTMENT", "Bangalore", "HSR", 2, 28000.0, 56000.0, Constants.STATUS_DRAFT)
        );
    }

    @Test
    @DisplayName("Composes Predicates with and/negate and transforms via Function chains")
    void testPredicateCompositionAndFunctionChaining() {
        Predicate<Property> bangaloreApprovedAffordable = FilterEngine.IS_APPROVED
                .and(FilterEngine.byCity("Bangalore"))
                .and(FilterEngine.IS_AFFORDABLE);

        List<Property> matches = engine.filter(sampleProperties(), bangaloreApprovedAffordable);
        assertEquals(1, matches.size());
        assertEquals("Budget Studio", matches.get(0).getTitle());

        List<String> tags = engine.filterAndTransform(
                sampleProperties(),
                bangaloreApprovedAffordable,
                FilterEngine.SUMMARY_FORMATTER.andThen(FilterEngine.UPPERCASE_TAG)
        );
        assertEquals(1, tags.size());
        assertTrue(tags.get(0).contains("BUDGET STUDIO"));
    }

    @Test
    @DisplayName("Lambda SearchStrategy and Consumer processing work without anonymous classes")
    void testLambdaStrategyAndConsumer() {
        SearchStrategy strategy = FilterEngine.lambdaCityAndBudgetStrategy();
        SearchCriteria defaults = FilterEngine.DEFAULT_CRITERIA_SUPPLIER.get();

        assertTrue(strategy.matches(sampleProperties().get(0), defaults));
        assertFalse(strategy.matches(sampleProperties().get(1), defaults));

        List<Long> visitedIds = new ArrayList<>();
        engine.processMatching(sampleProperties(), FilterEngine.byMinBhk(3), p -> visitedIds.add(p.getId()));
        assertEquals(List.of(2L), visitedIds);
    }
}
