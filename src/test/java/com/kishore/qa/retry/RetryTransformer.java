package com.kishore.qa.retry;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
// Internal TestNG class (not API-stable): it is @Test's default retryAnalyzer in TestNG 7.x
// and has no public alternative. If a TestNG upgrade breaks compilation here, check this first.
import org.testng.internal.annotations.DisabledRetryAnalyzer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies RetryAnalyzer to every @Test at runtime, so no test needs
 * @Test(retryAnalyzer = ...) and a new test can't forget it.
 *
 * Must be registered in testng.xml. @Listeners on a class is too late for an
 * annotation transformer: TestNG has already read the annotations by then.
 *
 * Selective:
 *  - @NoRetry on the method or its class   -> no retry
 *  - an explicit @Test(retryAnalyzer = X)  -> left alone, X wins
 *  - everything else                       -> RetryAnalyzer
 */
public class RetryTransformer implements IAnnotationTransformer {

    private static final Logger log = LogManager.getLogger(RetryTransformer.class);

    // TestNG calls transform() many times for the same target: every lookup of a
    // class-level @Test (UserCrudTest has one for singleThreaded) runs it again, and
    // it also passes that class's setup methods. Found on Day 21: ~40 duplicate lines.
    // Each exclusion is logged once, and only for real @Test methods.
    private static final Set<String> LOGGED_EXCLUSIONS = ConcurrentHashMap.newKeySet();

    @Override
    @SuppressWarnings("rawtypes")   // signature fixed by TestNG's interface
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {

        // DisabledRetryAnalyzer is @Test's default (TestNG 7): anything else was set explicitly
        if (annotation.getRetryAnalyzerClass() != DisabledRetryAnalyzer.class) {
            return;
        }

        NoRetry noRetry = findNoRetry(testClass, testMethod);
        if (noRetry != null) {
            boolean isTestMethod = testMethod != null
                    && testMethod.isAnnotationPresent(org.testng.annotations.Test.class);
            if (isTestMethod && LOGGED_EXCLUSIONS.add(describe(testClass, testMethod))) {
                log.info("Retry disabled for {}: {}", describe(testClass, testMethod), noRetry.reason());
            }
            return;
        }

        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }

    // Method-level @NoRetry first, then the class that declares the method
    private NoRetry findNoRetry(Class<?> testClass, Method testMethod) {
        if (testMethod != null) {
            NoRetry onMethod = testMethod.getAnnotation(NoRetry.class);
            return onMethod != null ? onMethod : testMethod.getDeclaringClass().getAnnotation(NoRetry.class);
        }
        // @Test placed on the class itself
        return testClass != null ? testClass.getAnnotation(NoRetry.class) : null;
    }

    private String describe(Class<?> testClass, Method testMethod) {
        if (testMethod != null) {
            return testMethod.getDeclaringClass().getSimpleName() + "." + testMethod.getName();
        }
        return testClass != null ? testClass.getSimpleName() : "unknown";
    }
}