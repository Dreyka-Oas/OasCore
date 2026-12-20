package oas.dreyka.oascore.fixture.api;

public final class FixtureApi {
    private FixtureApi() {
    }

    public static String greet(String caller) {
        return "fixture api answered " + caller;
    }
}
