package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CoreExercise implements Exercise {

    REVERSE_CORKSCREW_CRUNCH("Reverse Corkscrew Crunch"),
    UPPER_CIRCLE_CRUNCH("Upper Circle Crunch");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.CORE;
    }
}
