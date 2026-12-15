package ru.course.graphapp;
import org.junit.jupiter.api.Test;
import ru.course.graphapp.service.PerformanceTimer;
import static org.junit.jupiter.api.Assertions.assertTrue;
class PerformanceTimerTest {
    @Test
    void measuresPositiveTime() throws InterruptedException {
        var timer = new PerformanceTimer();
        timer.start();
        Thread.sleep(10);
        timer.stop();

        assertTrue(timer.getElapsedMillis() >= 9.0);
    }
}