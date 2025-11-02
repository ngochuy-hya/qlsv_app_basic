package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.R;
import com.example.qlsv.Entity.TrainingProgram;

import java.util.List;

public class TrainingProgramCardAdapter extends RecyclerView.Adapter<TrainingProgramCardAdapter.ViewHolder> {

    private Context context;
    private List<TrainingProgram> programList;

    public TrainingProgramCardAdapter(Context context, List<TrainingProgram> programList) {
        this.context = context;
        this.programList = programList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_training_program, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TrainingProgram program = programList.get(position);
        holder.txtName.setText(program.getName());
        holder.txtDescription.setText(program.getDescription());
        holder.txtDuration.setText(program.getDuration());
    }

    @Override
    public int getItemCount() {
        return programList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDescription, txtDuration;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDuration = itemView.findViewById(R.id.txtDuration);
        }
    }
}
