package org.fitness.models;

import lombok.Data;
import org.fitness.models.exercise.Exercise;

import java.util.Date;

@Data
public class SetEntry {

    Date date;

    Integer repetitions;

    Integer set;

    Exercise exercise;

    Double weight;

    Failure failure;

}
