package org.fitness.repository;

import org.fitness.models.SetEntry;

import java.util.List;

public interface FitnessRepository {

     List<SetEntry> getEntries();

     void saveEntry(SetEntry entry);

}
