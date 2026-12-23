package com.kishore.qa.groups;

// Group names used in @Test(groups = ...). Run one with: mvn clean test -Dgroups=smoke
public final class TestGroups {

    private TestGroups() {
    }

    public static final String SMOKE = "smoke";             // the 3 most important tests
    public static final String REGRESSION = "regression";   // all tests

    public static final String API = "api";
    public static final String UI = "ui";
    public static final String HYBRID = "hybrid";
}
