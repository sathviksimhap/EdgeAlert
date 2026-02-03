package com.example.smartalarm.ui.create;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.smartalarm.R;
import com.example.smartalarm.data.local.entity.TriggerEntity;
import com.example.smartalarm.domain.trigger.TriggerType;
import com.example.smartalarm.ui.viewmodel.AlarmViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CreateAlarmFragment extends Fragment {

    private AlarmViewModel viewModel;
    private TextView textSummary;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_alarm, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AlarmViewModel.class);

        android.widget.TimePicker timePicker = view.findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true); // Preference? Defaulting to 24h for simplicity
        
        View layoutLocation = view.findViewById(R.id.layoutLocation);
        EditText editLocation = view.findViewById(R.id.editLocation);
        
        View layoutWeather = view.findViewById(R.id.layoutWeather);
        android.widget.Spinner spinnerWeather = view.findViewById(R.id.spinnerWeather);

        android.widget.Spinner spinnerType = view.findViewById(R.id.spinnerTriggerType);
        EditText editLabel = view.findViewById(R.id.editLabel);

        // Type Logic
        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                // 0: Time, 1: Location, 2: Weather (Matches arrays.xml order)
                timePicker.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
                layoutLocation.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
                layoutWeather.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // Save Logic
        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String label = editLabel.getText().toString().trim();
            if (label.isEmpty()) {
                label = "Alarm"; // Default
            }

            TriggerEntity trigger = null;
            int typeIdx = spinnerType.getSelectedItemPosition();
            
            if (typeIdx == 0) { // Time
                // Get time from TimePicker
                int hour = timePicker.getHour();
                int min = timePicker.getMinute();
                String timeVal = String.format("%02d:%02d", hour, min);
                trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.TIME, timeVal);
                
            } else if (typeIdx == 1) { // Location
                String locVal = editLocation.getText().toString();
                if (locVal.isEmpty()) {
                     Toast.makeText(getContext(), "Location required", Toast.LENGTH_SHORT).show();
                     return;
                }
                trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.LOCATION, locVal);
                
            } else if (typeIdx == 2) { // Weather
                 String weatherVal = spinnerWeather.getSelectedItem().toString();
                 trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.WEATHER, weatherVal);
            }

            if (trigger != null) {
                List<TriggerEntity> singleList = new ArrayList<>();
                singleList.add(trigger);
                viewModel.saveAlarm(label, singleList, false); 
                Navigation.findNavController(view).popBackStack();
            }
        });

        // Discard Logic
        view.findViewById(R.id.btnDiscard).setOnClickListener(v -> {
            Navigation.findNavController(view).popBackStack();
        });
    }
}
