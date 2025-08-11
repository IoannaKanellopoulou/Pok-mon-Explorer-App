package com.example.pokmonapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * This adapter is responsible for:
 *  - Managing a list of PokemonBasic objects
 *  - Creating and binding ViewHolders for each item
 *  - Handling item click events via a listener interface
 */

public class PokemonAdapter extends RecyclerView.Adapter<PokemonAdapter.VH> {


    // Callback interface for handling item clicks.
    // Implemented by activities/fragments to receive selected Pokémon.
    public interface OnItemClickListener {
        void onItemClick(PokemonBasic item);
    }
    // The list of Pokémon to display in the RecyclerView
    private final List<PokemonBasic> data = new ArrayList<>();
    // Listener to handle click events
    private OnItemClickListener listener;

    // Default constructor
    public PokemonAdapter() {}

    // Constructor to initialize adapter with a pre-existing list and click listener.
    public PokemonAdapter(List<PokemonBasic> initial, OnItemClickListener l) {
        if (initial != null) data.addAll(initial);
        this.listener = l;
    }

    public void setOnItemClickListener(OnItemClickListener l) { this.listener = l; }

    // Add a batch of Pokémon to the existing list and refresh the RecyclerView.
    public void addPokemonList(List<PokemonBasic> more) {
        if (more == null || more.isEmpty()) return;
        int start = data.size();
        data.addAll(more);
        notifyItemRangeInserted(start, more.size());
    }

    // Clear all items from the adapter and refresh the RecyclerView.
    public void clear() {
        data.clear();
        notifyDataSetChanged();
    }

    // Called when RecyclerView needs a new ViewHolder.
    // Inflates the item layout and returns a new ViewHolder instance.

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pokemon, parent, false);
        return new VH(v);
    }

    // Binds data to an existing ViewHolder for the given position.
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PokemonBasic item = data.get(position);
        h.name.setText(item.getName());
        // Load the Pokémon image with Picasso, handle missing/empty URLs
        String img = item.getUrl();
        if (img != null && !img.isEmpty()) {
            Picasso.get().load(img).into(h.image);
        } else {
            h.image.setImageDrawable(null);
        }
        // Handle item click
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });
    }

    // return Number of items in the adapter
    @Override
    public int getItemCount() { return data.size(); }

    // ViewHolder class for holding item views.
    // Holds references to the name TextView and image ImageView.
    static class VH extends RecyclerView.ViewHolder {
        TextView name;
        ImageView image;
        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtName);
            image = itemView.findViewById(R.id.imgPokemon);
        }
    }
}
