package com.example.group10.util;
import com.example.group10.config.AppConstants;
import com.example.group10.models.Job;

import java.util.ArrayList;
import java.util.List;

public class JobFilterUtil {
    private JobFilterUtil(){}
    public static Job[] filterByQuery(Job[] jobs, String query) {
        if (query == null || query.trim().isEmpty()) {
            return jobs;
        }

        query = query.trim().toLowerCase();
        List<Job> filteredJobs = new ArrayList<>();
        for (Job job : jobs) {
            if (job.getTitle().toLowerCase().contains(query) ||
                job.getDescription().toLowerCase().contains(query)) {
                filteredJobs.add(job);
            }
        }

        return filteredJobs.toArray(new Job[0]);
    }

    public static Job[] filterByCategory(Job[] jobs, String categoryName) {
        if (categoryName == null || categoryName.equalsIgnoreCase(AppConstants.JOB_CATEGORY_DEFAULT_VALUE)) {
            return jobs;
        }

        List<Job> filteredJobs = new ArrayList<>();
        for (Job job : jobs) {
            if (job.getCategory().name().equalsIgnoreCase(categoryName)) {
                filteredJobs.add(job);
            }
        }

        return filteredJobs.toArray(new Job[0]);
    }

    public static Job[] filterByDistance(Job[] jobs, int distance) {
        List<Job> filteredJobs = new ArrayList<>();
        for (Job job : jobs) {
            if (job.getDistanceFromUserKm() <= distance) {
                filteredJobs.add(job);
            }
        }

        return filteredJobs.toArray(new Job[0]);
    }
}
