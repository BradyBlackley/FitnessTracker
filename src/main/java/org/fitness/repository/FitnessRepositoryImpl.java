package org.fitness.repository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import org.fitness.config.ApplicationProperties;
import org.fitness.mappers.ExerciseMapper;
import org.fitness.models.Failure;
import org.fitness.models.SetEntry;
import org.fitness.models.health.BodyCompositionEntry;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.io.UncheckedIOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FitnessRepositoryImpl implements FitnessRepository {

    private static final Path FITNESS_CSV_PATH = Path.of("fitness.csv");
    private static final Path BODY_COMPOSITION_CSV_PATH = Path.of("body-composition.csv");
    private static final Path BACKUP_DIRECTORY =
            ApplicationProperties.getBackupDirectory();

    private static final String[] FITNESS_HEADERS = {
            "date",
            "repetitions",
            "set",
            "exerciseType",
            "exercise",
            "weight",
            "failureSet",
            "failureRepetition"
    };

    private static final String[] BODY_COMPOSITION_HEADERS = {
            "date",
            "weightInLbs",
            "bodyFatPercentage"
    };

    private static final CSVFormat FITNESS_CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(FITNESS_HEADERS)
            .setSkipHeaderRecord(true)
            .get();

    private static final CSVFormat BODY_COMPOSITION_CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(BODY_COMPOSITION_HEADERS)
            .setSkipHeaderRecord(true)
            .get();

    @Override
    public List<SetEntry> getSetEntries() {

        List<SetEntry> entries = new ArrayList<>();

        if (Files.notExists(FITNESS_CSV_PATH)) {
            return entries;
        }

        try (
                Reader reader = Files.newBufferedReader(
                        FITNESS_CSV_PATH,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = FITNESS_CSV_FORMAT.parse(reader)
        ) {

            for (CSVRecord record : parser) {

                SetEntry entry = new SetEntry();

                LocalDate date = LocalDate.parse(
                        record.get("date")
                );

                entry.setDate(Date.from(
                        date.atStartOfDay(
                                ZoneId.systemDefault()
                        ).toInstant()
                ));

                entry.setRepetitions(
                        Integer.valueOf(
                                record.get("repetitions")
                        )
                );

                entry.setSet(
                        Integer.valueOf(
                                record.get("set")
                        )
                );

                entry.setExercise(
                        ExerciseMapper.fromCsv(
                                record.get("exerciseType"),
                                record.get("exercise")
                        )
                );

                String weightValue = record.get("weight");

                if (weightValue == null || weightValue.isBlank()) {

                    entry.setWeight(null);

                } else {

                    entry.setWeight(
                            Double.valueOf(weightValue.trim())
                    );
                }

                String failureSet = record.get("failureSet");

                String failureRepetition =
                        record.get("failureRepetition");

                if (!failureSet.isEmpty()
                        && !failureRepetition.isEmpty()) {

                    Failure failure = new Failure();

                    failure.setSet(
                            Integer.valueOf(failureSet)
                    );

                    failure.setRepetition(
                            Integer.valueOf(failureRepetition)
                    );

                    entry.setFailure(failure);
                }

                entries.add(entry);
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to read fitness entries",
                    e
            );
        }

        return entries;
    }

    @Override
    public void saveSetEntry(SetEntry entry) {

        try {

            boolean writeHeader = Files.notExists(FITNESS_CSV_PATH)
                    || Files.size(FITNESS_CSV_PATH) == 0;

            try (
                    Writer writer = Files.newBufferedWriter(
                            FITNESS_CSV_PATH,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.APPEND
                    );

                    CSVPrinter printer = new CSVPrinter(
                            writer,
                            CSVFormat.DEFAULT
                    )
            ) {

                if (writeHeader) {
                    printer.printRecord((Object[]) FITNESS_HEADERS);
                }

                LocalDate date = entry.getDate()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                Failure failure = entry.getFailure();

                printer.printRecord(
                        date,
                        entry.getRepetitions(),
                        entry.getSet(),

                        ExerciseMapper.getExerciseType(
                                entry.getExercise()
                        ),

                        ExerciseMapper.getExerciseName(
                                entry.getExercise()
                        ),

                        entry.getWeight(),

                        failure != null
                                ? failure.getSet()
                                : "",

                        failure != null
                                ? failure.getRepetition()
                                : ""
                );

                backupCsv(FITNESS_CSV_PATH);
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to save fitness entry",
                    e
            );
        }
    }

    @Override
    public List<BodyCompositionEntry> getBodyCompositionEntries() {

        List<BodyCompositionEntry> entries = new ArrayList<>();

        if (Files.notExists(BODY_COMPOSITION_CSV_PATH)) {
            return entries;
        }

        try (
                Reader reader = Files.newBufferedReader(
                        BODY_COMPOSITION_CSV_PATH,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = BODY_COMPOSITION_CSV_FORMAT.parse(reader)
        ) {

            for (CSVRecord record : parser) {

                BodyCompositionEntry entry = new BodyCompositionEntry();

                LocalDate date = LocalDate.parse(
                        record.get("date")
                );

                entry.setDate(Date.from(
                        date.atStartOfDay(
                                ZoneId.systemDefault()
                        ).toInstant()
                ));

                entry.setWeightInLbs(
                        Double.valueOf(
                                record.get("weightInLbs")
                        )
                );

                entry.setBodyFatPercentage(
                        Double.valueOf(
                                record.get("bodyFatPercentage")
                        )
                );

                entries.add(entry);
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to read body composition entries",
                    e
            );
        }

        return entries;
    }

    @Override
    public void saveBodyCompositionEntry(BodyCompositionEntry entry) {

        try {

            boolean writeHeader = Files.notExists(BODY_COMPOSITION_CSV_PATH)
                    || Files.size(BODY_COMPOSITION_CSV_PATH) == 0;

            try (
                    Writer writer = Files.newBufferedWriter(
                            BODY_COMPOSITION_CSV_PATH,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.APPEND
                    );

                    CSVPrinter printer = new CSVPrinter(
                            writer,
                            CSVFormat.DEFAULT
                    )
            ) {

                if (writeHeader) {
                    printer.printRecord((Object[]) BODY_COMPOSITION_HEADERS);
                }

                LocalDate date = entry.getDate()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                printer.printRecord(
                        date,
                        entry.getWeightInLbs(),
                        entry.getBodyFatPercentage()
                );

                backupCsv(BODY_COMPOSITION_CSV_PATH);
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to save body composition entry",
                    e
            );
        }
    }

    private void backupCsv(Path source) {

        try {

            Files.createDirectories(BACKUP_DIRECTORY);

            Path destination = BACKUP_DIRECTORY.resolve(
                    source.getFileName()
            );

            Files.copy(
                    source,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to back up CSV file: " + source,
                    e
            );
        }
    }
}