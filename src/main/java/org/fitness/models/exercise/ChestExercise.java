package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ChestExercise implements Exercise {

    BENCH_PRESS("Bench Press"),
    DECLINE_BENCH_PRESS("Decline Bench Press"),
    INCLINE_BENCH_PRESS("Incline Bench Press"),
    PEC_FLYS("Pec Flys"),
    UNDERHAND_CABLE_FLYS("Underhand Cable Flys");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.CHEST;
    }
}
