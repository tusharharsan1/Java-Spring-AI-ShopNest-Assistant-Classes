// Class 2 (given): checks the Java rules on SearchCriteria. No model and no services are needed.
package com.scaler.shopnest.assistant.chat;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class SearchCriteriaTest {

    @Test
    void oneWordAndABudgetIsFine() {
        assertThat(new SearchCriteria("laptop", new BigDecimal("600")).problem()).isNull();
    }

    @Test
    void noBudgetIsFine() {
        assertThat(new SearchCriteria("laptop", null).problem()).isNull();
    }

    @Test
    void emptyQueryIsRejected() {
        assertThat(new SearchCriteria(" ", null).problem()).isEqualTo("query is empty");
    }

    @Test
    void twoWordsAreRejected() {
        assertThat(new SearchCriteria("gaming laptop", new BigDecimal("600")).problem()).isEqualTo("query must be one word");
    }

    @Test
    void zeroBudgetIsRejected() {
        assertThat(new SearchCriteria("laptop", BigDecimal.ZERO).problem()).isEqualTo("maxPrice must be more than 0");
    }

    @Test
    void negativeBudgetIsRejected() {
        assertThat(new SearchCriteria("laptop", new BigDecimal("-50")).problem()).isEqualTo("maxPrice must be more than 0");
    }
}
