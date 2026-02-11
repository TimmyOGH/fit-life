package com.paingphyomyatdin.fitlife;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

// Adapter for binding workout routine data to recycler view cards
public class WorkoutRoutineAdapter
        extends RecyclerView.Adapter<WorkoutRoutineAdapter.WorkoutViewHolder> {

    // Workout routines list
    private List<WorkoutRoutine> workoutRoutineList;
    private OnRoutineClickListener listener;

    // Constructor
    public WorkoutRoutineAdapter(List<WorkoutRoutine> workoutRoutineList,
                                 OnRoutineClickListener listener) {
        this.workoutRoutineList = workoutRoutineList;
        this.listener = listener;
    }

    // Workout routine click listener
    public interface OnRoutineClickListener {
        void onRoutineClick(WorkoutRoutine routine);
    }

    // Fill card view layout for each workout routine
    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.workout_routine_item, parent, false);
        return new WorkoutViewHolder(view);
    }

    // Reference to views within a workout routine card
    static class WorkoutViewHolder extends RecyclerView.ViewHolder {

        TextView titleText;
        ImageView backgroundImage, checkCircle;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.workoutRoutineCardTitle);
            backgroundImage = itemView.findViewById(R.id.workoutRoutineBg);
            checkCircle = itemView.findViewById(R.id.workoutRoutineCheckCircle);
        }
    }

    // Bind workout routine data to card
    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        WorkoutRoutine routine = workoutRoutineList.get(position);

        // Listen click event on routine
        holder.itemView.setOnClickListener(v -> {
            listener.onRoutineClick(routine);
        });

        holder.titleText.setText(routine.getTitle());

        // Reset image
        holder.backgroundImage.setImageResource(R.drawable.preview_img);

        // Load image using glide
        String imageUrl = routine.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.preview_img)
                    .error(R.drawable.preview_img)
                    .into(holder.backgroundImage);
        }

        // Changes based on routine isCompleted
        if (routine.getIsCompleted()) {
            holder.checkCircle.setVisibility(View.VISIBLE);
            holder.titleText.setAlpha(0.5f);
        } else {
            holder.checkCircle.setVisibility(View.GONE);
            holder.titleText.setAlpha(1.0f);
        }
    }

    // Get total number of routines
    @Override
    public int getItemCount() {
        return workoutRoutineList.size();
    }
}