package com.alicandogru.skinapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alicandogru.skinapplication.databinding.RecyclerRowBinding;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class DataAdapter extends RecyclerView.Adapter<DataAdapter.DataHolder> {


    private ArrayList<Data> dataArrayList;

    public void setFilteredList(ArrayList<Data> filteredList){
        this.dataArrayList = filteredList;

    }

    public DataAdapter(ArrayList<Data> dataArrayList) {
        this.dataArrayList = dataArrayList;
    }

    @NonNull
    @Override
    public DataHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerRowBinding recyclerRowBinding = RecyclerRowBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false);
        return new DataHolder(recyclerRowBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull DataHolder holder, int position) {
        Picasso.get().load(dataArrayList.get(position).downloadUrl).into(holder.recyclerRowBinding.recyclerviewRowImageview);
        holder.recyclerRowBinding.recyclerviewRowLabelText.setText(dataArrayList.get(position).label);
    }

    @Override
    public int getItemCount() {
        return dataArrayList.size();
    }

    class DataHolder extends RecyclerView.ViewHolder{


        RecyclerRowBinding recyclerRowBinding;

        public DataHolder(RecyclerRowBinding recyclerRowBinding) {
            super(recyclerRowBinding.getRoot());
            this.recyclerRowBinding = recyclerRowBinding;
        }
    }
}
