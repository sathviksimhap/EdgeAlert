package com.example.smartalarm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartalarm.R;
import com.example.smartalarm.data.local.entity.AlarmEntity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class AlarmAdapter extends ListAdapter<AlarmEntity, AlarmAdapter.AlarmViewHolder> {

    private final OnAlarmStatusChangedListener listener;

    public interface OnAlarmStatusChangedListener {
        void onStatusChanged(AlarmEntity alarm, boolean isEnabled);
        void onDeleteClicked(AlarmEntity alarm);
    }

    public AlarmAdapter(OnAlarmStatusChangedListener listener) {
        super(new DiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alarm, parent, false);
        return new AlarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class AlarmViewHolder extends RecyclerView.ViewHolder {
        private final TextView textName;
        private final TextView textLogic;
        private final SwitchMaterial switchEnabled;
        private final android.widget.ImageButton btnDelete;

        public AlarmViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textLogic = itemView.findViewById(R.id.textLogicSummary);
            switchEnabled = itemView.findViewById(R.id.switchEnabled);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(AlarmEntity alarm) {
            textName.setText(alarm.name);
            // Logic summary is hard to stringify generic trees.
            // For now, placeholder. Ideally LogicNode has .toString() or recursive print
            textLogic.setText("Complex Logic"); 
            
            switchEnabled.setOnCheckedChangeListener(null);
            switchEnabled.setChecked(alarm.isEnabled);
            switchEnabled.setOnCheckedChangeListener((v, isChecked) -> {
                listener.onStatusChanged(alarm, isChecked);
            });
            
            btnDelete.setOnClickListener(v -> listener.onDeleteClicked(alarm));
        }
    }

    static class DiffCallback extends DiffUtil.ItemCallback<AlarmEntity> {
        @Override
        public boolean areItemsTheSame(@NonNull AlarmEntity oldItem, @NonNull AlarmEntity newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull AlarmEntity oldItem, @NonNull AlarmEntity newItem) {
            return oldItem.name.equals(newItem.name) && oldItem.isEnabled == newItem.isEnabled;
        }
    }
}
