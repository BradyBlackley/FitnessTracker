package org.fitness.repository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import org.fitness.mappers.ExerciseMapper;
import org.fitness.models.Failure;
import org.fitness.models.SetEntry;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.io.UncheckedIOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FitnessRepositoryImpl implements FitnessRepository {

    private static final Path CSV_PATH = Path.of("fitness.csv");

    private static final String[] HEADERS = {
            "date",
            "repetitions",
            "set",
            "exerciseType",
            "exercise",
            "weight",
            "failureSet",
            "failureRepetition"
    };

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(HEADERS)
            .setSkipHeaderRecord(true)
            .get();

    @Override
    public List<SetEntry> getEntries() {

        List<SetEntry> entries = new ArrayList<>();

        if (Files.notExists(CSV_PATH)) {
            return entries;
        }

        try (
                Reader reader = Files.newBufferedReader(
                        CSV_PATH,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = CSV_FORMAT.parse(reader)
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
    public void saveEntry(SetEntry entry) {

        try {

            boolean writeHeader = Files.notExists(CSV_PATH)
                    || Files.size(CSV_PATH) == 0;

            try (
                    Writer writer = Files.newBufferedWriter(
                            CSV_PATH,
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
                    printer.printRecord((Object[]) HEADERS);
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
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to save fitness entry",
                    e
            );
        }
    }
}