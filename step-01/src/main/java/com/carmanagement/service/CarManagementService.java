package com.carmanagement.service;

import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.carmanagement.agentic.FeedbackVerdict;
import com.carmanagement.agentic.agents.CleaningAgent;
import com.carmanagement.agentic.trace.WorkflowResult;
import com.carmanagement.agentic.trace.WorkflowTrace;
import com.carmanagement.model.CarInfo;
import com.carmanagement.model.CarStatus;

@ApplicationScoped
public class CarManagementService {

    private static final String TYPE = "agent";

    @Inject
    CleaningAgent cleaningAgent;

    public WorkflowResult processCarReturn(Integer carNumber, String feedback) {
        CarInfo carInfo = findCarInfo(carNumber);
        if (carInfo == null) {
            throw new IllegalArgumentException("Car not found with number: " + carNumber);
        }

        WorkflowTrace.start(TYPE, carNumber, feedback);
        String result = cleaningAgent.processCleaning(carInfo, carNumber, feedback);

        boolean cleaning = FeedbackVerdict.required(result, "CLEANING_NOT_REQUIRED");
        Map<String, Object> intake = WorkflowTrace.intake(
                cleaning ? result : "CLEANING_NOT_REQUIRED",
                null,
                null,
                "",
                null);
        WorkflowTrace.assignment(TYPE, intake);

        String action = WorkflowTrace.statusFor(intake);
        persistOutcome(carNumber, action);
        carInfo = findCarInfo(carNumber);

        WorkflowTrace.applyTools(carNumber, WorkflowTrace.snapshot(carInfo), intake);
        WorkflowTrace.done(TYPE, carNumber, action);
        return WorkflowTrace.response(carInfo, TYPE, intake);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    CarInfo findCarInfo(Integer carNumber) {
        return CarInfo.findById(carNumber);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    void persistOutcome(Integer carNumber, String action) {
        CarInfo carInfo = CarInfo.findById(carNumber);
        carInfo.status = CarStatus.valueOf(action);
        carInfo.persist();
    }
}
