package org.fitness.service;

import org.fitness.mappers.ExerciseMapper;
import org.fitness.models.Failure;
import org.fitness.models.SetEntry;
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
    public List<SetEntry> getEntries() {

        List<SetEntry> entries = repository.getEntries();

        List<SetEntry> copies = new ArrayList<>();

        for (SetEntry entry : entries) {
            copies.add(copyEntry(entry));
        }

        return copies;
    }

    @Override
    public void saveEntry(SetEntry entry) {

        validateEntry(entry);

        repository.saveEntry(copyEntry(entry));
    }

    private void validateEntry(SetEntry entry) {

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
}