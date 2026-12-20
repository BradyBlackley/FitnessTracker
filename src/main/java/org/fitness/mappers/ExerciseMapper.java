package org.fitness.mappers;

import org.fitness.models.exercise.*;

public final class ExerciseMapper {

    private ExerciseMapper() {
    }

    public static Exercise fromCsv(
            String exerciseType,
            String exerciseName) {

        return switch (ExerciseType.valueOf(exerciseType)) {

            case ARMS -> ArmExercise.valueOf(exerciseName);
            case BACK -> BackExercise.valueOf(exerciseName);
            case CHEST -> ChestExercise.valueOf(exerciseName);
            case COMPOUND -> CompoundExercise.valueOf(exerciseName);
            case CORE -> CoreExercise.valueOf(exerciseName);
            case LEGS -> LegExercise.valueOf(exerciseName);
            case SHOULDERS_AND_NECK ->
                    ShouldersAndNeckExercise.valueOf(exerciseName);
        };
    }

    public static String getExerciseType(Exercise exercise) {

        for (ExerciseType type : ExerciseType.values()) {

            if (type.getExerciseClass().isInstance(exercise)) {
                return type.name();
            }
        }

        throw new IllegalArgumentException(
                "Unsupported exercise: " + exercise
        );
    }

    public static String getExerciseName(Exercise exercise) {

        return ((Enum<?>) exercise).name();
    }
}