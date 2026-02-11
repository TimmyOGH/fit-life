package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

// Adapter for binding exercise data to recycler view cards
public class ExerciseAdapter
        extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    // Exercises list
    private List<Exercise> exerciseList;
    private OnExerciseCheckedListener listener;
    private String routineId;
    private ActivityResultLauncher<Intent> editExerciseLauncher;
    private boolean selectionMode = false;
    private OnSelectionChangedListener selectionListener;

    // Constructor
    public ExerciseAdapter(List<Exercise> exerciseList,
                           OnExerciseCheckedListener listener,
                           OnSelectionChangedListener selectionListener,
                           String routineId,
                           ActivityResultLauncher<Intent> editExerciseLauncher) {
        this.exerciseList = exerciseList;
        this.listener = listener;
        this.selectionListener = selectionListener;
        this.routineId = routineId;
        this.editExerciseLauncher = editExerciseLauncher;
    }

    // Callback interface for checked exercise
    public interface OnExerciseCheckedListener {
        void onExerciseChecked(Exercise exercise, boolean isChecked);
    }

    // Callback interface for selection
    public interface OnSelectionChangedListener {
        void onSelectionChanged(int selectedCount, boolean selectionMode);
    }

    // Fill card view layout for each exercise
    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.exercise_item, parent, false);
        return new ExerciseViewHolder(view);
    }

    // Reference to views within an exercise card
    static class ExerciseViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardView;
        TextView name, sets, reps, equipment, instruction;
        MaterialCheckBox isCompleted;
        ImageView editIcon;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.exerciseCardView);
            name = itemView.findViewById(R.id.exerciseName);
            sets = itemView.findViewById(R.id.exerciseSetsValue);
            reps = itemView.findViewById(R.id.exerciseRepsValue);
            equipment = itemView.findViewById(R.id.exerciseEquipmentValue);
            instruction = itemView.findViewById(R.id.exerciseInstructionValue);
            isCompleted = itemView.findViewById(R.id.exerciseCbo);
            editIcon = itemView.findViewById(R.id.editIcon);
        }
    }

    // Bind exercise data to card
    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {

        Exercise e = exerciseList.get(position);

        holder.name.setText(e.getName());
        holder.sets.setText(String.valueOf(e.getSets()));
        holder.reps.setText(String.valueOf(e.getReps()));
        holder.equipment.setText(e.getEquipment());
        holder.instruction.setText(e.getInstruction());
        holder.isCompleted.setOnCheckedChangeListener(null);
        holder.isCompleted.setChecked(e.getIsCompleted());

        // Listen event on checkbox
        holder.isCompleted.setOnCheckedChangeListener((
                buttonView, isChecked) -> {
            e.setIsCompleted(isChecked);
            listener.onExerciseChecked(e, isChecked);
        });

        // Listen event on edit icon
        holder.editIcon.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EditExerciseActivity.class);

            intent.putExtra("ROUTINE_ID", routineId);
            intent.putExtra("EXERCISE_ID", e.getId());
            intent.putExtra("NAME", e.getName());
            intent.putExtra("SETS", e.getSets());
            intent.putExtra("REPS", e.getReps());
            intent.putExtra("EQUIPMENT", e.getEquipment());
            intent.putExtra("INSTRUCTION", e.getInstruction());

            editExerciseLauncher.launch(intent);
        });

        // Listen event on long press
        holder.itemView.setOnLongClickListener(v -> {
            if (!selectionMode) {
                selectionMode = true;
            }

            e.setSelected(!e.isSelected());
            notifyItemChanged(position);
            notifySelectionChanged();
            return true;
        });

        // Toggle selection
        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                e.setSelected(!e.isSelected());

                if (getSelectedCount() == 0) {
                    selectionMode = false;
                }

                notifyItemChanged(position);
                notifySelectionChanged();
            }
        });

        // Set bg color based on selection
        holder.cardView.setChecked(e.isSelected());
        holder.cardView.setCardBackgroundColor(
                ContextCompat.getColor(
                        holder.itemView.getContext(),
                        e.isSelected() ? R.color.faint_blue : R.color.white
                )
        );
    }

    // Notify selection changed
    private void notifySelectionChanged() {
        if (selectionListener != null) {
            selectionListener.onSelectionChanged(getSelectedCount(), selectionMode);
        }
    }

    // Method to get list of selected exercises
    public List<Exercise> getSelectedExercises() {
        List<Exercise> selected = new ArrayList<>();
        for (Exercise e : exerciseList) {
            if (e.isSelected()) {
                selected.add(e);
            }
        }
        return selected;
    }

    // Get selected exercise count
    private int getSelectedCount() {
        int count = 0;
        for (Exercise e : exerciseList) {
            if (e.isSelected()) count++;
        }
        return count;
    }

    // Clear selection
    public void clearSelection() {
        for (Exercise e : exerciseList) {
            e.setSelected(false);
        }
        selectionMode = false;
        notifyDataSetChanged();
        notifySelectionChanged();
    }

    // Get total number of exercises
    @Override
    public int getItemCount() {
        return exerciseList.size();
    }
}