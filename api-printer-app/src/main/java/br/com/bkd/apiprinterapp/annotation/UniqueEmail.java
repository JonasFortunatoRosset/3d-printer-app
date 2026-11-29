package br.com.bkd.apiprinterapp.annotation;

import br.com.bkd.apiprinterapp.validation.UniqueEmailValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueEmailValidator.class)
public @interface UniqueEmail {
    // Specifications to the Java Bean Validation
    String message() default "Email is already in use";
    Class<?> [] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
