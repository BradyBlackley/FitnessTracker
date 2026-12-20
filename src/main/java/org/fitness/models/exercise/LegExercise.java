package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LegExercise implements Exercise {

    BULGARIAN_SPLIT_SQUAT("Bulgarian Split Squats"),
    CALF_RAISES("Calf Raises"),
    LUNGES("Lunges"),
    SINGLE_LEG_DEADLIFT("Single Leg Deadlifts"),
    SQUAT("Squats");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.LEGS;
    }
}
