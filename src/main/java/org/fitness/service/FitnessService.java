package org.fitness.service;

import org.fitness.models.SetEntry;
import org.fitness.models.health.BodyCompositionEntry;

import java.util.List;

public interface FitnessService {

    List<SetEntry> getSetEntries();

    void saveSetEntry(SetEntry entry);

    List<BodyCompositionEntry> getBodyCompositionEntries();

    void saveBodyCompositionEntry(BodyCompositionEntry entry);

}
