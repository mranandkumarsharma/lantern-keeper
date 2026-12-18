package com.jade;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the five levels shipped in assets/levels. */
class LevelFilesTest {
    private static String read(int stage) throws IOException {
        try (ZipFile zip = new ZipFile("assets/levels/Level " + stage + ".level")) {
            return new String(zip.getInputStream(zip.entries().nextElement()).readAllBytes());
        }
    }

    private static int count(String text, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(text);
        int found = 0;
        while (matcher.find()) found++;
        return found;
    }

    @Test
    void eachHasOneHeroAndAnExit() throws IOException {
        for (int n = 1; n <= LevelTemplate.STAGES; n++) {
            String level = read(n);
            assertEquals(1, count(level, "\"PlayerController\""), "Level " + n);
            assertEquals(1, count(level, "\"ExitLamp\""), "Level " + n);
            assertEquals("Stage " + n, LevelTemplate.difficultyOf("Level " + n));
        }
    }

    @Test
    void eachHasMoreEnemiesThanTheOneBefore() throws IOException {
        int previous = 0;
        for (int n = 1; n <= LevelTemplate.STAGES; n++) {
            int enemies = count(read(n), "\"(MiteAI|BeetleAI)\"");
            assertTrue(enemies > previous, "Level " + n);
            previous = enemies;
        }
    }

    @Test
    void onlyTheBuiltInNamesCountAsStages() {
        assertEquals(3, LevelTemplate.stageOf("Level 3"));
        assertEquals(0, LevelTemplate.stageOf("Level 6"));
        assertEquals(0, LevelTemplate.stageOf("Default"));
    }
}
