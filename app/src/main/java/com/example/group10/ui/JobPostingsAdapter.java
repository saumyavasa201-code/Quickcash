package com.example.group10.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.group10.R;
import com.example.group10.models.Job;

public class JobPostingsAdapter extends RecyclerView.Adapter<JobPostingsAdapter.ViewHolder>{

    private Job[] jobPostings;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView jobTitleTextView;
        private final TextView jobCategoryTextView;
        private final TextView jobDistanceTextView;

        public ViewHolder(View view) {
            super(view);

            jobTitleTextView = (TextView) view.findViewById(R.id.job_title);
            jobCategoryTextView = (TextView) view.findViewById(R.id.job_category);
            jobDistanceTextView = (TextView) view.findViewById(R.id.job_distance);
        }

        public TextView getJobTitleTextView() {
            return jobTitleTextView;
        }

        public TextView getJobCategoryTextView() {
            return jobCategoryTextView;
        }

        public TextView getJobDistanceTextView() {
            return jobDistanceTextView;
        }
    }

    /**
     * Initialize the dataset of the Adapter
     *
     * @param jobPostings Job[] containing the data to populate views to be used
     * by RecyclerView
     */
    public JobPostingsAdapter(Job[] jobPostings) {
        this.jobPostings = jobPostings;
    }

    public void updateData(Job[] newJobPostings) {
        this.jobPostings = newJobPostings;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.fragment_job_postings_list, viewGroup, false);

        return new ViewHolder(view);
    }

    // Replace the contents of a view
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        Job job = jobPostings[position];
        viewHolder.getJobTitleTextView().setText(job.getTitle());
        viewHolder.getJobCategoryTextView().setText(job.getCategory().name());

        float distance = job.getDistanceFromUserKm();
        String distanceText = String.format("%.1f km", distance); // format to 1 decimal
        viewHolder.getJobDistanceTextView().setText(distanceText);
    }

    @Override
    public int getItemCount() {
        return jobPostings != null ? jobPostings.length : 0;
    }
}
