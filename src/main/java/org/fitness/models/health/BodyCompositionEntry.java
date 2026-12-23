package org.fitness.models.health;

import lombok.Data;

import java.util.Date;

@Data
public class BodyCompositionEntry {

    Date date;

    Double weightInLbs;

    Double bodyFatPercentage;

}
