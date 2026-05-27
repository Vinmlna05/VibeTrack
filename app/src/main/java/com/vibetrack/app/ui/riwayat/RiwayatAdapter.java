package com.vibetrack.app.ui.riwayat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vibetrack.app.R;
import com.vibetrack.app.data.model.DailyLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {
    private final List<DailyLog> logs = new ArrayList<>();
    private final OnItemClickListener listener;
    public interface OnItemClickListener {
        void onItemClick(DailyLog log);
    }
    public RiwayatAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<DailyLog> newLogs) {
        logs.clear();
        if (newLogs != null) {
            logs.addAll(newLogs);
        }
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyLog log = logs.get(position);
        holder.bind(log, listener);
    }
    @Override
    public int getItemCount() {
        return logs.size();
    }
    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvEmoji, tvDate, tvEnergy, tvNotesSnippet;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvEnergy = itemView.findViewById(R.id.tvEnergy);
            tvNotesSnippet = itemView.findViewById(R.id.tvNotesSnippet);
        }
        void bind(DailyLog log, OnItemClickListener listener) {
            tvEmoji.setText(log.getMoodEmoji());
            tvDate.setText(formatDate(log.getDateString()));
            tvEnergy.setText(String.valueOf(log.getEnergyLevel()));

            if (log.getNotes() != null && !log.getNotes().isEmpty()) {
                String snippet = log.getNotes().length() > 50
                        ? log.getNotes().substring(0, 50) + "..."
                        : log.getNotes();
                tvNotesSnippet.setText(snippet);
            } else {
                tvNotesSnippet.setText("");
            }

            itemView.setOnClickListener(v -> listener.onItemClick(log));
        }
        private String formatDate(String dateString) {
            if (dateString == null) return "";
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(dateString);
                SimpleDateFormat display = new SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"));
                return display.format(date);
            } catch (Exception e) {
                return dateString;
            }
        }
    }
}
