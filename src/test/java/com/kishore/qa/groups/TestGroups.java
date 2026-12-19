package com.kishore.qa.groups;

/**
 * TestNG group names, as constants: a typo in @Test(groups = ...) is then a
 * compile error instead of a test that silently belongs to no group.
 * (A typo on the command line, e.g. -Dgroups=smok, still selects nothing: the
 * CI workflow's "Verify tests actually ran" step fails the build on 0 tests.)
 *
 * Two independent dimensions, so a test can be e.g. SMOKE + API:
 *
 *  Purpose
 *   SMOKE      If one of these fails, the build is unusable and nothing else
 *              is worth running. Deliberately small (3 tests, one per layer):
 *                - LoginTest.testValidLogin: login is the gate to every user flow,
 *                  and it proves the test account (secrets) works
 *                - ProductAPITest.testGetAllProducts: the API is up and serving data
 *                - HybridTest: account creation via API + login via UI, so the two
 *                  layers work together
 *              Not "the fast ones": a fast test that isn't critical stays out.
 *   REGRESSION Every test today. It becomes useful the day a test is left out
 *              on purpose (e.g. quarantined while a known bug is fixed).
 *
 *  Layer
 *   API / UI / HYBRID  Same split as the <test> blocks in testng.xml, but the
 *              blocks only organise the suite file and the report categories;
 *              they can't be selected from the command line. Groups can:
 *              mvn test -Dgroups=api, or combined: -Dgroups=smoke,api (OR).
 */
public final class TestGroups {

    private TestGroups() {
        // constants only
    }

    public static final String SMOKE = "smoke";
    public static final String REGRESSION = "regression";

    public static final String API = "api";
    public static final String UI = "ui";
    public static final String HYBRID = "hybrid";
}
