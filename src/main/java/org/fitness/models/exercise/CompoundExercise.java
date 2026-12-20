package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CompoundExercise implements Exercise {

    DEADLIFTS("Deadlifts"),
    POWER_SNATCH("Power Snatch");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.COMPOUND;
    }
}
