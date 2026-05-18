package com.example.sirh.shared.seeder;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DataSeeder {
    /**
     * @return the unique name of the component, corresponding to the endpoint path
     */
    String getComponentName();

    /**
     * Executes the seeding script for the component
     */
    void seed();

    /**
     * Clears all simulated seeded data for the component
     */
    void clear();

    /**
     * Centralized helper to delete entities one by one, skipping those with active dependencies.
     */
    default <T> void safeClear(JpaRepository<T, ?> repository) {
        List<T> entities = repository.findAll();
        int deletedCount = 0;
        int skippedCount = 0;

        for (T entity : entities) {
            try {
                repository.delete(entity);
                repository.flush();
                deletedCount++;
            } catch (Exception e) {
                skippedCount++;
            }
        }
        System.out.println("Cleared " + getComponentName() + ": " + deletedCount + " deleted, " + skippedCount + " skipped due to dependencies.");
    }
}
