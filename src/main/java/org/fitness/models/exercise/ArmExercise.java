package org.fitness.models.exercise;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArmExercise implements Exercise {

    BICEP_CURLS("Bicep Curls"),
    DIPS("Dips"),
    SKULL_CRUSHERS("Skull Crushers"),
    WRIST_ROLLER_EXTENSION("Wrist Rollers (Extension)"),
    WRIST_ROLLER_FLEXION("Wrist Rollers (Flexion)");

    private final String name;

    @Override
    public ExerciseType getType() {
        return ExerciseType.ARMS;
    }
}
