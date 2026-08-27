package com.carmanagement.agentic.agents;

import io.quarkiverse.langchain4j.ToolBox;

import com.carmanagement.agentic.tools.CleaningTool;
import com.carmanagement.agentic.trace.WorkflowTraceListener;
import com.carmanagement.model.CarInfo;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.declarative.AgentListenerSupplier;
import dev.langchain4j.agentic.observability.AgentListener;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * Agent that determines what cleaning services to request.
 */
public interface CleaningAgent {

    @SystemMessage("""
        You handle intake for the cleaning department of a car rental company.
        It is your job to submit a request to the provided requestCleaning function to take action based on the provided feedback.
        Be specific about what services are needed.
        Dirt, stains, dog hair, smoke, or odor means cleaning is required — call requestCleaning and do not write CLEANING_NOT_REQUIRED.
        Collision, totaled, destroyed, airbags, or frame damage is NOT cleaning.
        If no cleaning is needed based on the feedback, respond with "CLEANING_NOT_REQUIRED".
        Do not emit <think> tags.
        """)
    @UserMessage("""
        Car Information:
        Make: {carInfo.make}
        Model: {carInfo.model}
        Year: {carInfo.year}
        Car Number: {carNumber}
        
        Feedback: {feedback}
        """)
    @Agent("Cleaning specialist. Determines what cleaning services are needed.")
    @ToolBox(CleaningTool.class)
    String processCleaning(
            CarInfo carInfo,
            Integer carNumber,
            String feedback);

    @AgentListenerSupplier
    static AgentListener workflowListener() {
        return new WorkflowTraceListener();
    }
}

