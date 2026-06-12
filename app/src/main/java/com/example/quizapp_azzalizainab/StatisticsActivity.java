package com.example.quizapp_azzalizainab;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    LineChart lineChart;
    RecyclerView rvScores;
    DatabaseHelper db;
    List<ScoreItem> scoreList;
    String userEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        db = new DatabaseHelper(this);
        lineChart = findViewById(R.id.lineChart);
        rvScores = findViewById(R.id.rvScores);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userEmail = user.getEmail();
        }

        setupChart();
        loadData();
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setDrawGridBackground(false);
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        lineChart.getAxisRight().setEnabled(false);
    }

    private void loadData() {
        scoreList = new ArrayList<>();
        List<Entry> entries = new ArrayList<>();
        Cursor cursor = db.getAllScores(userEmail);

        int index = 0;
        if (cursor != null && cursor.moveToLast()) { // Du plus ancien au plus récent pour le graphique
            do {
                int scoreValue = cursor.getInt(1); // COL_SCORE_VALUE
                String category = cursor.getString(2); // COL_SCORE_CATEGORY
                String date = cursor.getString(4); // COL_SCORE_DATE (index 4 car email est à 3)
                
                scoreList.add(0, new ScoreItem(scoreValue, category, date)); 
                entries.add(new Entry(index++, scoreValue));
            } while (cursor.moveToPrevious());
            cursor.close();
        }

        if (entries.isEmpty()) {
            lineChart.setNoDataText("Aucune donnée disponible pour le moment.");
            lineChart.invalidate();
            return;
        }

        // Configurer le graphique
        LineDataSet dataSet = new LineDataSet(entries, "Évolution du Score");
        dataSet.setColor(Color.parseColor("#6200EE"));
        dataSet.setCircleColor(Color.parseColor("#6200EE"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();

        // Configurer la liste
        rvScores.setLayoutManager(new LinearLayoutManager(this));
        rvScores.setAdapter(new ScoreAdapter(scoreList));
    }

    // --- Classes Internes pour l'Adapter ---
    
    static class ScoreItem {
        int score;
        String category;
        String date;
        ScoreItem(int score, String category, String date) { 
            this.score = score; 
            this.category = category;
            this.date = date; 
        }
    }

    class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ViewHolder> {
        List<ScoreItem> items;
        ScoreAdapter(List<ScoreItem> items) { this.items = items; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_score, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ScoreItem item = items.get(position);
            holder.tvScoreValue.setText(item.score + "/5 (" + item.category + ")");
            holder.tvDate.setText(item.date);
        }

        @Override
        public int getItemCount() { return items.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvScoreValue, tvDate;
            ViewHolder(View v) {
                super(v);
                tvScoreValue = v.findViewById(R.id.tvScoreValue);
                tvDate = v.findViewById(R.id.tvDate);
            }
        }
    }
}
