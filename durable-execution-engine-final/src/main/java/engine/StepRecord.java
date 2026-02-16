package engine;

import java.time.Instant;

public record StepRecord(
        String workflowId,
        String stepKey,
        StepStatus status,
        String output,
        Instant updatedAt
) {}