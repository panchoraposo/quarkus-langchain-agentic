package com.carmanagement.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Record representing the conditions of a car.
 *
 * @param generalCondition A description of the car's general condition
 * @param carAssignment    Indicates the action required
 * @param intake           Camel-compatible intake flags for the JSON envelope
 */
public record CarConditions(String generalCondition, CarAssignment carAssignment, @JsonIgnore Map<String, Object> intake) {
    public CarConditions(String generalCondition, CarAssignment carAssignment) {
        this(generalCondition, carAssignment, Map.of());
    }
}
