package shelftrack.service;

import org.junit.jupiter.api.Test;
import shelftrack.app.AppInfo;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppInfoTest {

    @Test
    void shouldContainExpectedApplicationMetadata() {
        assertEquals("ShelfTrack", AppInfo.APPLICATION_NAME);
        assertEquals("Курсова робота", AppInfo.COURSE_TITLE);
        assertEquals("Система електронного обліку товарів на складі", AppInfo.PROJECT_TOPIC);
        assertEquals("Завірюха Олександр Вікторович", AppInfo.STUDENT_NAME);
        assertEquals("ІО-41", AppInfo.STUDENT_GROUP);
    }
}
