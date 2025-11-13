package com.example.td_2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

public class HistoryAdapter extends ListAdapter <HistoryItem, HistoryAdapter.ViewHolder> {

    public HistoryAdapter(){
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<HistoryItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<HistoryItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull HistoryItem oldItem, @NonNull HistoryItem newItem) {
            return oldItem == newItem;
        }

        @Override
        public boolean areContentsTheSame(@NonNull HistoryItem oldItem, @NonNull HistoryItem newItem) {
            return Objects.equals(oldItem.expression, newItem.expression)
                    && Objects.equals(oldItem.result, newItem.result);
        }
    };

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView expressionView;
        TextView resultView;

        ViewHolder(View itemView) {
            super(itemView);
            expressionView = itemView.findViewById(android.R.id.text1);
            resultView = itemView.findViewById(android.R.id.text2);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = getItem(position);
        holder.expressionView.setText(item.expression);
        holder.resultView.setText(item.result);
    }
}
