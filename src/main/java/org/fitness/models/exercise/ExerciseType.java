package org.fitness.models.exercise;

public enum ExerciseType {

    ARMS(ArmExercise.class),
    BACK(BackExercise.class),
    CHEST(ChestExercise.class),
    COMPOUND(CompoundExercise.class),
    CORE(CoreExercise.class),
    LEGS(LegExercise.class),
    SHOULDERS_AND_NECK(ShouldersAndNeckExercise.class);

    private final Class<? extends Exercise> exerciseClass;

    ExerciseType(Class<? extends Exercise> exerciseClass) {
        this.exerciseClass = exerciseClass;
    }

    public Class<? extends Exercise> getExerciseClass() {
        return exerciseClass;
    }

}
