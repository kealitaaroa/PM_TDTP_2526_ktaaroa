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
        holder.expressionView.setText(item.expression);
        holder.resultView.setText(item.result);
    }
}
