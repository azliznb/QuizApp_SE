package com.example.quizapp_azzalizainab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecentScoreAdapter extends RecyclerView.Adapter<RecentScoreAdapter.ViewHolder> {

    private List<RecentScore> recentScores;

    public RecentScoreAdapter(List<RecentScore> recentScores) {
        this.recentScores = recentScores;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_score, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentScore score = recentScores.get(position);
        holder.tvCategory.setText(score.getCategory());
        holder.tvDate.setText(score.getDate());
        holder.tvScoreValue.setText(score.getScore() + "%");
    }

    @Override
    public int getItemCount() {
        return recentScores.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDate, tvScoreValue;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvRecentCategory);
            tvDate = itemView.findViewById(R.id.tvRecentDate);
            tvScoreValue = itemView.findViewById(R.id.tvRecentScoreValue);
        }
    }
}
