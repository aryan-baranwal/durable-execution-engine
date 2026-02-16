package app;

import engine.DurableContext;
import examples.onboarding.EmployeeOnboardingWorkflow;

public class Main {

    public static void main(String[] args) throws Exception {
        DurableContext ctx = new DurableContext("employee-onboarding");
        EmployeeOnboardingWorkflow.run(ctx);
        System.out.println("Workflow execution complete.");
    }
}