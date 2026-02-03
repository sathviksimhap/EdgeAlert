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

    private String selectedTimeValue = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_alarm, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AlarmViewModel.class);

        EditText editName = view.findViewById(R.id.editName);
        android.widget.RadioGroup radioType = view.findViewById(R.id.radioGroupType);
        View inputTime = view.findViewById(R.id.btnSelectTime);
        EditText inputLocation = view.findViewById(R.id.editLocation);
        android.widget.Spinner inputWeather = view.findViewById(R.id.spinnerWeather);
        textSummary = view.findViewById(R.id.textTriggerSummary); // Reused for validation/status

        // Toggle visibility
        radioType.setOnCheckedChangeListener((group, checkedId) -> {
            inputTime.setVisibility(checkedId == R.id.radioTypeTime ? View.VISIBLE : View.GONE);
            inputLocation.setVisibility(checkedId == R.id.radioTypeLocation ? View.VISIBLE : View.GONE);
            inputWeather.setVisibility(checkedId == R.id.radioTypeWeather ? View.VISIBLE : View.GONE);
        });

        view.findViewById(R.id.btnSelectTime).setOnClickListener(v -> showTimePicker());

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = editName.getText().toString();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Name required", Toast.LENGTH_SHORT).show();
                return;
            }

            TriggerEntity trigger = null;
            int typeId = radioType.getCheckedRadioButtonId();
            
            if (typeId == R.id.radioTypeTime) {
                if (selectedTimeValue == null) {
                     Toast.makeText(getContext(), "Please select a time", Toast.LENGTH_SHORT).show();
                     return;
                }
                trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.TIME, selectedTimeValue);
            } else if (typeId == R.id.radioTypeLocation) {
                String locVal = inputLocation.getText().toString();
                if (locVal.isEmpty()) {
                     Toast.makeText(getContext(), "Location required", Toast.LENGTH_SHORT).show();
                     return;
                }
                trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.LOCATION, locVal);
            } else if (typeId == R.id.radioTypeWeather) {
                 String weatherVal = inputWeather.getSelectedItem().toString();
                 trigger = new TriggerEntity(UUID.randomUUID().toString(), TriggerType.WEATHER, weatherVal);
            }

            if (trigger != null) {
                List<TriggerEntity> singleList = new ArrayList<>();
                singleList.add(trigger);
                // "Description" is the third arg now? NO, wait, we need to add description support to ViewModel/Entity
                // For now, let's just save. ViewModel still expects boolean for AND/OR, we pass false (doesn't matter for single)
                viewModel.saveAlarm(name, singleList, false); 
                Navigation.findNavController(view).popBackStack();
            }
        });
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(getContext(), (view, hourOfDay, minute) -> {
            selectedTimeValue = String.format("%02d:%02d", hourOfDay, minute);
            textSummary.setText("Selected Time: " + selectedTimeValue);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }
}
