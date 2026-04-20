package com.qa.webshop.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * IAnnotationTransformer that programmatically applies RetryAnalyzer
 * to ALL test methods in the suite — without requiring each @Test annotation
 * to explicitly declare retryAnalyzer = RetryAnalyzer.class.
 *
 * This is the preferred enterprise approach: centralised retry policy
 * applied via listener, not scattered across individual test methods.
 *
 * Registered in testng-suite XML:
 *   <listeners>
 *     <listener class-name="com.qa.webshop.listeners.RetryListener"/>
 *   </listeners>
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {
        // Only attach if no custom retry analyzer is already set
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
