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

        holder.expressionView.setText(item.expression);
        holder.resultView.setText(item.result);
    }
}
