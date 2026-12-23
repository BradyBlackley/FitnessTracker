package org.fitness.service;

import org.fitness.mappers.ExerciseMapper;
import org.fitness.models.Failure;
import org.fitness.models.SetEntry;
import org.fitness.models.health.BodyCompositionEntry;
import org.fitness.repository.FitnessRepository;
import org.fitness.repository.FitnessRepositoryImpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class FitnessServiceImpl implements FitnessService {

    private final FitnessRepository repository;

    public FitnessServiceImpl() {
        this(new FitnessRepositoryImpl());
    }

    public FitnessServiceImpl(FitnessRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public List<SetEntry> getSetEntries() {

        List<SetEntry> entries = repository.getSetEntries();

        List<SetEntry> copies = new ArrayList<>();

        for (SetEntry entry : entries) {
            copies.add(copyEntry(entry));
        }

        return copies;
    }

    @Override
    public void saveSetEntry(SetEntry entry) {

        validateSetEntry(entry);

        repository.saveSetEntry(copyEntry(entry));
    }

    @Override
    public List<BodyCompositionEntry> getBodyCompositionEntries() {
        List<BodyCompositionEntry> entries = repository.getBodyCompositionEntries();

        List<BodyCompositionEntry> copies = new ArrayList<>();

        for (BodyCompositionEntry entry : entries) {
            copies.add(copyEntry(entry));
        }

        return copies;
    }

    @Override
    public void saveBodyCompositionEntry(BodyCompositionEntry entry) {

        validateBodyCompositionEntry(entry);

        repository.saveBodyCompositionEntry(copyEntry(entry));
    }

    private void validateSetEntry(SetEntry entry) {

        if (entry == null) {
            throw new IllegalArgumentException(
                    "Set entry cannot be null."
            );
        }

        if (entry.getDate() == null) {
            throw new IllegalArgumentException(
                    "Workout date is required."
            );
        }

        if (entry.getRepetitions() == null
                || entry.getRepetitions() <= 0) {

            throw new IllegalArgumentException(
                    "Repetitions must be greater than zero."
            );
        }

        if (entry.getSet() == null
                || entry.getSet() <= 0) {

            throw new IllegalArgumentException(
                    "Set number must be greater than zero."
            );
        }

        if (entry.getExercise() == null) {
            throw new IllegalArgumentException(
                    "Exercise is required."
            );
        }

        ExerciseMapper.getExerciseType(entry.getExercise());

        if (entry.getWeight() != null) {

            if (!Double.isFinite(entry.getWeight())
                    || entry.getWeight() < 0) {

                throw new IllegalArgumentException(
                        "Weight must be a valid, non-negative number."
                );
            }
        }

        validateFailure(entry.getFailure());
    }

    private void validateBodyCompositionEntry(BodyCompositionEntry entry) {

        if (entry == null) {
            throw new IllegalArgumentException(
                    "Set entry cannot be null."
            );
        }

        if (entry.getDate() == null) {
            throw new IllegalArgumentException(
                    "Date is required."
            );
        }

        if (entry.getWeightInLbs() == null
                || entry.getWeightInLbs() <= 0) {

            throw new IllegalArgumentException(
                    "Weight in lbs must be greater than zero."
            );
        }

        if (entry.getBodyFatPercentage() == null
                || entry.getBodyFatPercentage() <= 0) {

            throw new IllegalArgumentException(
                    "Body fat percentage must be greater than 0%."
            );
        }

        if (entry.getBodyFatPercentage() > 100) {

            throw new IllegalArgumentException(
                    "Body fat percentage must be less than 100%."
            );
        }
    }

    private void validateFailure(Failure failure) {

        if (failure == null) {
            return;
        }

        if (failure.getSet() == null
                || failure.getSet() <= 0) {

            throw new IllegalArgumentException(
                    "Failure set must be greater than zero."
            );
        }

        if (failure.getRepetition() == null
                || failure.getRepetition() <= 0) {

            throw new IllegalArgumentException(
                    "Failure repetition must be greater than zero."
            );
        }
    }

    private SetEntry copyEntry(SetEntry original) {

        SetEntry copy = new SetEntry();

        copy.setDate(
                new Date(original.getDate().getTime())
        );

        copy.setRepetitions(original.getRepetitions());
        copy.setSet(original.getSet());
        copy.setExercise(original.getExercise());
        copy.setWeight(original.getWeight());

        if (original.getFailure() != null) {

            Failure failure = new Failure();

            failure.setSet(
                    original.getFailure().getSet()
            );

            failure.setRepetition(
                    original.getFailure().getRepetition()
            );

            copy.setFailure(failure);
        }

        return copy;
    }

    private BodyCompositionEntry copyEntry(BodyCompositionEntry original) {

        BodyCompositionEntry copy = new BodyCompositionEntry();

        copy.setDate(
                new Date(original.getDate().getTime())
        );
        copy.setWeightInLbs(original.getWeightInLbs());
        copy.setBodyFatPercentage(original.getBodyFatPercentage());

        return copy;
    }
}