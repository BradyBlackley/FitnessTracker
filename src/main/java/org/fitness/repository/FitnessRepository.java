package org.fitness.repository;

import org.fitness.models.SetEntry;
import org.fitness.models.health.BodyCompositionEntry;

import java.util.List;

public interface FitnessRepository {

     List<SetEntry> getSetEntries();

     void saveSetEntry(SetEntry entry);

     List<BodyCompositionEntry> getBodyCompositionEntries();

     void saveBodyCompositionEntry(BodyCompositionEntry entry);

}
