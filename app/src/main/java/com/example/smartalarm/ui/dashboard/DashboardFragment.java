package com.example.smartalarm.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartalarm.R;
import com.example.smartalarm.ui.adapter.AlarmAdapter;
import com.example.smartalarm.ui.viewmodel.AlarmViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DashboardFragment extends Fragment {

    private AlarmViewModel viewModel;
    private AlarmAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AlarmViewModel.class);
        
        RecyclerView recyclerView = view.findViewById(R.id.recyclerAlarms);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new AlarmAdapter(new AlarmAdapter.OnAlarmStatusChangedListener() {
            @Override
            public void onStatusChanged(com.example.smartalarm.data.local.entity.AlarmEntity alarm, boolean isEnabled) {
                viewModel.updateAlarmStatus(alarm, isEnabled);
            }

            @Override
            public void onDeleteClicked(com.example.smartalarm.data.local.entity.AlarmEntity alarm) {
                viewModel.deleteAlarm(alarm);
            }
        });
        recyclerView.setAdapter(adapter);

        viewModel.getAlarms().observe(getViewLifecycleOwner(), alarms -> {
            adapter.submitList(alarms);
        });

        FloatingActionButton fab = view.findViewById(R.id.fabAddAlarm);
        fab.setOnClickListener(v -> {
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.action_dashboard_to_create);
        });
    }
}
