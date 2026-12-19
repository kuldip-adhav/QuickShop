package com.example.ecommerceapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.R;

import java.util.List;

public class SearchSuggestionAdapter extends RecyclerView.Adapter<SearchSuggestionAdapter.ViewHolder> {

    private final List<String> suggestions;
    private final OnSuggestionClickListener listener;
    private final boolean isRecentSearch;

    public interface OnSuggestionClickListener {
        void onSuggestionClick(String query);
    }

    public SearchSuggestionAdapter(List<String> suggestions, boolean isRecentSearch, OnSuggestionClickListener listener) {
        this.suggestions = suggestions;
        this.isRecentSearch = isRecentSearch;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // FIXED: Using R.layout instead of R.id for inflation
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_suggestion_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String suggestion = suggestions.get(position);
        holder.suggestionText.setText(suggestion);
        
        if (isRecentSearch) {
            holder.suggestionIcon.setImageResource(R.drawable.ic_baseline_history_24);
        } else {
            holder.suggestionIcon.setImageResource(R.drawable.ic_baseline_search_24);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSuggestionClick(suggestion);
            }
        });
    }

    @Override
    public int getItemCount() {
        return suggestions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView suggestionText;
        ImageView suggestionIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            suggestionText = itemView.findViewById(R.id.suggestion_text);
            suggestionIcon = itemView.findViewById(R.id.suggestion_icon);
        }
    }
}
