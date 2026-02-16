package engine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DurableEngineTest {

    @Test
    void testStepMemoization() throws Exception {
        DurableContext ctx = new DurableContext("test-workflow");

        String first = ctx.step(() -> "hello", String.class);
        String second = ctx.step(() -> "should-not-run", String.class);

        assertEquals("hello", second);
    }
}