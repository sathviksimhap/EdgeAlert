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
    private List<TriggerEntity> tempTriggers = new ArrayList<>();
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

        textSummary = view.findViewById(R.id.textTriggerSummary);
        EditText editName = view.findViewById(R.id.editName);
        RadioButton radioOr = view.findViewById(R.id.radioOr);

        view.findViewById(R.id.btnAddTime).setOnClickListener(v -> showTimePicker());
        view.findViewById(R.id.btnAddLocation).setOnClickListener(v -> showLocationDialog());
        view.findViewById(R.id.btnAddWeather).setOnClickListener(v -> showWeatherDialog());

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = editName.getText().toString();
            if (name.isEmpty() || tempTriggers.isEmpty()) {
                Toast.makeText(getContext(), "Name and Triggers required", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.saveAlarm(name, tempTriggers, radioOr.isChecked());
            Navigation.findNavController(view).popBackStack();
        });
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(getContext(), (view, hourOfDay, minute) -> {
            String value = String.format("%02d:%02d", hourOfDay, minute);
            addTrigger(TriggerType.TIME, value);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void showLocationDialog() {
        // Mock dialog taking Lat,Lon,Radius
        EditText input = new EditText(getContext());
        input.setHint("Lat,Lon,Radius (e.g. 37.4, -122.0, 100)");
        new AlertDialog.Builder(getContext())
                .setTitle("Location Trigger")
                .setView(input)
                .setPositiveButton("Add", (d, w) -> {
                    addTrigger(TriggerType.LOCATION, input.getText().toString());
                }).show();
    }

    private void showWeatherDialog() {
        // Mock simple choice
        String[] options = {"Clear", "Rain", "Snow", "Cloudy"};
        new AlertDialog.Builder(getContext())
                .setTitle("Weather Condition")
                .setItems(options, (d, which) -> {
                    addTrigger(TriggerType.WEATHER, options[which]);
                }).show();
    }

    private void addTrigger(TriggerType type, String value) {
        TriggerEntity t = new TriggerEntity(UUID.randomUUID().toString(), type, value);
        tempTriggers.add(t);
        updateSummary();
    }

    private void updateSummary() {
        textSummary.setText("Added Triggers: " + tempTriggers.size());
    }
}
