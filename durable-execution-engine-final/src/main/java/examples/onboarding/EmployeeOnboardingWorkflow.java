package examples.onboarding;

import engine.DurableContext;

public class EmployeeOnboardingWorkflow {

    public static void run(DurableContext ctx) throws Exception {

        ctx.step(() -> {
            System.out.println("Creating employee record...");
            return "EMP-001";
        }, String.class);

        ctx.step(() -> {
            System.out.println("Provisioning laptop...");
            return "LAPTOP-OK";
        }, String.class);

        ctx.step(() -> {
            System.out.println("Provisioning access...");
            return "ACCESS-OK";
        }, String.class);

        ctx.step(() -> {
            System.out.println("Sending welcome email...");
            return "EMAIL-SENT";
        }, String.class);
    }
}