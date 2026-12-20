package org.fitness;

import org.fitness.repository.FitnessRepository;
import org.fitness.repository.FitnessRepositoryImpl;

import org.fitness.service.FitnessService;
import org.fitness.service.FitnessServiceImpl;

import org.fitness.view.FitnessView;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Repository
            FitnessRepository repository =
                    new FitnessRepositoryImpl();

            // Service
            FitnessService service =
                    new FitnessServiceImpl(repository);

            // View
            FitnessView view =
                    new FitnessView(service);

            view.setVisible(true);
        });
    }
}