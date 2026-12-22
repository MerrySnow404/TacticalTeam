package com.merrysnow.tacticalteam;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Sample test for the shared source tree. Every target compiles this same file
 * into its own test source set, and `gradlew -p common test` runs it against the
 * standalone common classpath.
 */
class TacticalTeamCommonTest {
    @Test
    void sharedModuleIsReachable() {
        assertNotNull(TacticalTeamCommon.class.getName());
    }
}
