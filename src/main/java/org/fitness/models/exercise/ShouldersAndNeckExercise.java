package org.fitness.models.exercise;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ShouldersAndNeckExercise implements Exercise {

    LATERAL_RAISES("Lateral Raises"),
    SEATED_ARNOLD_PRESS("Seated Arnold Press"),
    SHOULDER_SHRUGS("Shoulder Shrugs"),
    STANDING_OVERHEAD_PRESS("Standing Overhead Press");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.SHOULDERS_AND_NECK;
    }
}
