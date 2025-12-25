package utils;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;

import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class LocationPicker {

    public interface OnLocationSelectedListener {
        void onLocationSelected(long locationId, String locationName);
    }

    private final AppRepository repository;
    private final LifecycleOwner lifecycleOwner;

    private MaterialAutoCompleteTextView picker;
    private OnLocationSelectedListener listener;

    private long selectedLocationId = 0;
    private boolean isProgrammaticChange = false;

    private final MediatorLiveData<List<Location>> filteredLocations = new MediatorLiveData<>();

    public LocationPicker(AppRepository repository, LifecycleOwner lifecycleOwner) {
        this.repository = repository;
        this.lifecycleOwner = lifecycleOwner;
    }

    public void setup(MaterialAutoCompleteTextView picker,
                      long initialLocationId,
                      OnLocationSelectedListener listener) {
        setup(picker, initialLocationId, null, listener);
    }

    public void setup(MaterialAutoCompleteTextView picker,
                      long initialLocationId,
                      Long forbiddenSubtreeRootId,
                      OnLocationSelectedListener listener) {

        this.picker = picker;
        this.listener = listener;
        this.selectedLocationId = initialLocationId;

        filteredLocations.setValue(null);

        setupBehavior();
        loadLocations(forbiddenSubtreeRootId);
    }

    private void loadLocations(Long forbiddenRootId) {
        LiveData<List<Location>> allLocations = repository.getLocationRepository().getAllLocations();

        if (forbiddenRootId == null || forbiddenRootId <= 0) {
            filteredLocations.addSource(allLocations, filteredLocations::setValue);
        } else {
            LiveData<List<Location>> subtree = repository.getLocationRepository()
                    .getLocationTreeLiveData(forbiddenRootId);

            filteredLocations.addSource(allLocations, all -> combine(all, subtree.getValue()));
            filteredLocations.addSource(subtree, sub -> combine(allLocations.getValue(), sub));
        }

        filteredLocations.observe(lifecycleOwner, this::updatePicker);
    }

    private void combine(List<Location> all, List<Location> subtree) {
        if (all == null) return;

        Set<Long> forbidden = new HashSet<>();
        if (subtree != null) {
            for (Location l : subtree) {
                forbidden.add(l.getId());
            }
        }

        List<Location> result = new ArrayList<>();
        for (Location l : all) {
            if (!forbidden.contains(l.getId())) {
                result.add(l);
            }
        }
        filteredLocations.setValue(result);
    }

    private void updatePicker(List<Location> locations) {
        if (locations == null || locations.isEmpty() || picker == null) {
            if (picker != null) picker.setAdapter(null);
            return;
        }

        List<String> names = new ArrayList<>();
        for (Location l : locations) {
            names.add(l.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                picker.getContext(),
                android.R.layout.simple_dropdown_item_1line,
                names
        );
        picker.setAdapter(adapter);

        if (selectedLocationId > 0) {
            for (int i = 0; i < locations.size(); i++) {
                if (locations.get(i).getId() == selectedLocationId) {
                    isProgrammaticChange = true;
                    picker.setText(locations.get(i).getName(), false);
                    isProgrammaticChange = false;

                    if (listener != null) {
                        listener.onLocationSelected(
                                locations.get(i).getId(),
                                locations.get(i).getName()
                        );
                    }
                    break;
                }
            }
        }
    }

    public void setSelectedLocation(long locationId) {
        this.selectedLocationId = locationId;
        List<Location> current = filteredLocations.getValue();
        if (current != null) {
            updatePicker(current);
        }
    }

    public long getSelectedLocationId() {
        return selectedLocationId;
    }

    private void setupBehavior() {
        picker.setOnClickListener(v -> {
            if (picker.getAdapter() != null && picker.getAdapter().getCount() > 0) {
                picker.showDropDown();
            }
        });

        picker.setOnItemClickListener((parent, view, position, id) -> {
            List<Location> list = filteredLocations.getValue();
            if (list != null && position >= 0 && position < list.size()) {
                Location loc = list.get(position);
                selectedLocationId = loc.getId();
                if (listener != null) {
                    listener.onLocationSelected(loc.getId(), loc.getName());
                }
            }
        });

        picker.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (isProgrammaticChange) return;
                if (s.length() == 0) {
                    selectedLocationId = 0;
                    if (listener != null) listener.onLocationSelected(0, "");
                }
            }
        });
    }
}
