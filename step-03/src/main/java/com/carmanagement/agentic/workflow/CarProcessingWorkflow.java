package com.carmanagement.agentic.workflow;

import com.carmanagement.agentic.FeedbackVerdict;
import com.carmanagement.agentic.agents.CarConditionFeedbackAgent;
import com.carmanagement.agentic.trace.WorkflowTrace;
import com.carmanagement.agentic.trace.WorkflowTraceListener;
import com.carmanagement.model.CarConditions;
import com.carmanagement.model.CarAssignment;
import com.carmanagement.model.CarInfo;
import dev.langchain4j.agentic.declarative.AgentListenerSupplier;
import dev.langchain4j.agentic.declarative.Output;
import dev.langchain4j.agentic.declarative.SequenceAgent;
import dev.langchain4j.agentic.observability.AgentListener;

/**
 * Workflow for processing car returns using a sequence of agents.
 */
public interface CarProcessingWorkflow {

    /**
     * Processes a car return by running feedback analysis and then appropriate actions.
     */
    @SequenceAgent(outputKey = "carProcessingAgentResult",
            subAgents = { FeedbackWorkflow.class, CarAssignmentWorkflow.class, CarConditionFeedbackAgent.class })
    CarConditions processCarReturn(
            CarInfo carInfo,
            Integer carNumber,
            String feedback);

    @AgentListenerSupplier
    static AgentListener workflowListener() {
        return new WorkflowTraceListener();
    }

    @Output
    static CarConditions output(String carCondition, String maintenanceRequest, String cleaningRequest) {
        CarAssignment carAssignment;
        if (isRequired(maintenanceRequest)) {
            carAssignment = CarAssignment.MAINTENANCE;
        } else if (isRequired(cleaningRequest)) {
            carAssignment = CarAssignment.CLEANING;
        } else {
            carAssignment = CarAssignment.NONE;
        }
        return new CarConditions(
                carCondition,
                carAssignment,
                WorkflowTrace.intake(
                        cleaningRequest, maintenanceRequest, null, carCondition, null));
    }

    private static boolean isRequired(String value) {
        return FeedbackVerdict.required(value, "NOT_REQUIRED");
    }
}


