package com.barneyb.aoc2026;

import org.junit.jupiter.api.condition.EnabledIf;

import java.io.File;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;

@Target(value = { ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@EnabledIf("com.barneyb.aoc2026.AocdConfigured$Test#isTokenConfigured")
public @interface AocdConfigured {

    class Test {

        static boolean isTokenConfigured() {
            Map<String, String> env = System.getenv();
            String session = env.get("AOC_SESSION");
            if (session != null && session.length() > 30) {
                // blindly trust
                return true;
            }
            String home = env.get("HOME");
            return home != null && new File(home, "/.config/aocd/token").exists();
        }

    }

}
