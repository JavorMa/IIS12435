package hr.algebra.issfinal.validation;

import java.util.List;

public record ValidationResult(
        boolean valid,
        List<String> errors
) {
}