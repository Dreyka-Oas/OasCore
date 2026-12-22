package oas.dreyka.oascore.fixture.api;

/** Small API the test mods call and change with their mixins. */
public final class FixtureApi {
    private FixtureApi() {
    }

    public static String greet(String caller) {
        return "fixture api answered " + caller;
    }
}
