package com.example.careercraft.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.careercraft.R;
import com.example.careercraft.models.Interview;
import java.util.List;

public class InterviewListAdapter extends RecyclerView.Adapter<InterviewListAdapter.VH> {
    private List<Interview> items;
    public InterviewListAdapter(List<Interview> items){ this.items = items; }

    @Override public VH onCreateViewHolder(ViewGroup parent, int viewType){
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_interview, parent, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(VH holder, int position){
        Interview it = items.get(position);
        holder.tvTitle.setText(it.getType());
        holder.tvSubtitle.setText(it.getDifficulty());
    }
    @Override public int getItemCount(){ return items.size(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView tvTitle, tvSubtitle;
        VH(View itemView){
            super(itemView);
            tvTitle = itemView.findViewById(R.id.item_title);
            tvSubtitle = itemView.findViewById(R.id.item_subtitle);
        }
    }
}
