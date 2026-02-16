package engine;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Callable;

public class DurableContext {

    private final String workflowId;
    private final PersistenceManager persistence;
    private static final Duration ZOMBIE_TIMEOUT = Duration.ofSeconds(5);

    public DurableContext(String workflowId) throws Exception {
        this.workflowId = workflowId;
        this.persistence = new PersistenceManager();
    }

    private String generateAutomaticStepKey() {
        StackTraceElement element = Thread.currentThread().getStackTrace()[3];
        return element.getClassName() + ":" + element.getMethodName() + ":" + element.getLineNumber();
    }

    public <T> T step(Callable<T> fn, Class<T> clazz) throws Exception {

        String stepKey = generateAutomaticStepKey();

        StepRecord existing = persistence.findStep(workflowId, stepKey);

        if (existing != null) {

            if (existing.status() == StepStatus.COMPLETED) {
                return JsonUtil.deserialize(existing.output(), clazz);
            }

            if (existing.status() == StepStatus.PENDING &&
                Duration.between(existing.updatedAt(), Instant.now()).compareTo(ZOMBIE_TIMEOUT) < 0) {
                throw new IllegalStateException("Step is currently running (possible concurrent execution).");
            }
        }

        persistence.upsertPending(workflowId, stepKey);

        T result = fn.call();

        persistence.markCompleted(workflowId, stepKey, JsonUtil.serialize(result));

        return result;
    }
}