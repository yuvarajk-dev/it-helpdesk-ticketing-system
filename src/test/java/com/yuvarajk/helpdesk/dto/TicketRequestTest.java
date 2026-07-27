package com.yuvarajk.helpdesk.dto;

import com.yuvarajk.helpdesk.model.Category;
import com.yuvarajk.helpdesk.model.Priority;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TicketRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void defaultConstructorUsesExpectedEnumDefaults() {
        TicketRequest request = new TicketRequest();

        assertThat(request.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(request.getCategory()).isEqualTo(Category.OTHER);
    }

    @Test
    void validRequestProducesNoViolations() {
        TicketRequest request = new TicketRequest("VPN issue", "Users cannot connect to the VPN service",
                Priority.HIGH, Category.NETWORK, "Asha");

        Set<ConstraintViolation<TicketRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void invalidRequestReportsFieldViolations() {
        TicketRequest request = new TicketRequest("", "short", null, null, "x".repeat(51));

        Set<ConstraintViolation<TicketRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("Title is required", "Description must be between 10 and 1000 characters",
                        "Priority is required", "Category is required", "Engineer name must not exceed 50 characters");
    }
}
