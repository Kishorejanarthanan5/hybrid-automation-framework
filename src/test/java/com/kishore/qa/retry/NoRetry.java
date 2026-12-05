package com.kishore.qa.retry;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Opts a test class or method out of the global retry (RetryTransformer).
 *
 * Use it for tests where running the same steps again is not safe, e.g.
 * stateful chains with non-idempotent steps (create, delete).
 *
 * reason is required, so every exclusion explains itself in the code and in
 * the log ("Retry disabled for ...: <reason>").
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)   // must survive to runtime: the transformer reads it via reflection
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface NoRetry {

    /** Why this test must not be retried. */
    String reason();
}
