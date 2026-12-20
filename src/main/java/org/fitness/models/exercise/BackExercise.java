package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BackExercise implements Exercise {

    BARBELL_ROWS("Barbell Rows"),
    PULL_UPS("Pull Ups");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.BACK;
    }
}
