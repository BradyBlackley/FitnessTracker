package org.fitness.service;

import org.fitness.models.SetEntry;

import java.util.List;

public interface FitnessService {

    List<SetEntry> getEntries();

    void saveEntry(SetEntry entry);

}
