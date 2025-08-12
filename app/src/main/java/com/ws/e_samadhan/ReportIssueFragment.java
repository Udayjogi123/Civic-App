package com.ws.e_samadhan;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ReportIssueFragment extends Fragment {

    private static final String TAG = "ReportIssueFragment";

    private EditText issueTitle, issueDescription;
    private Button selectPhotoButton, getLocationButton, submitButton;
    private ImageView issuePhoto;
    private TextView locationText;

    private Uri selectedPhotoUri;
    private FusedLocationProviderClient fusedLocationClient;
    private Location lastLocation;

    private StorageReference storageRef;
    private ApiService apiService;

    // Permission Request
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    getLastLocation();
                } else if (getContext() != null) {
                    Toast.makeText(getContext(), "Location permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    // Image Picker
    private final ActivityResultLauncher<String> selectImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoUri = uri;
                    issuePhoto.setImageURI(selectedPhotoUri);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_report_issue, container, false);

        issueTitle = view.findViewById(R.id.issue_title);
        issueDescription = view.findViewById(R.id.issue_description);
        selectPhotoButton = view.findViewById(R.id.select_photo_button);
        getLocationButton = view.findViewById(R.id.get_location_button);
        submitButton = view.findViewById(R.id.submit_button);
        issuePhoto = view.findViewById(R.id.issue_photo);
        locationText = view.findViewById(R.id.location_text);

        storageRef = FirebaseStorage.getInstance().getReference();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://your-api-base-url.com/") // TODO: Replace with your backend URL
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        selectPhotoButton.setOnClickListener(v -> selectImageLauncher.launch("image/*"));
        getLocationButton.setOnClickListener(v -> checkLocationPermissionAndGetLocation());
        submitButton.setOnClickListener(v -> submitReport());

        return view;
    }

    private void checkLocationPermissionAndGetLocation() {
        if (getContext() == null) return;

        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            getLastLocation();
        }
    }

    private void getLastLocation() {
        if (getContext() == null) return;

        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
                if (location != null) {
                    lastLocation = location;
                    locationText.setText("Lat: " + location.getLatitude() + ", Lng: " + location.getLongitude());
                    Toast.makeText(getContext(), "Location captured", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Could not get location. Try again.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void submitReport() {
        if (getContext() == null) return;

        String title = issueTitle.getText().toString().trim();
        String description = issueDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || selectedPhotoUri == null || lastLocation == null) {
            Toast.makeText(getContext(), "Please fill all fields, select a photo, and capture location.", Toast.LENGTH_LONG).show();
            return;
        }

        StorageReference photoRef = storageRef.child("issue_photos/" + System.currentTimeMillis() + ".jpg");
        photoRef.putFile(selectedPhotoUri)
                .addOnSuccessListener(taskSnapshot -> photoRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    sendReportToBackend(title, description, uri.toString());
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Photo upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Photo upload failed", e);
                });
    }

    private void sendReportToBackend(String title, String description, String photoUrl) {
        Issue issue = new Issue(title, description, photoUrl, lastLocation.getLatitude(), lastLocation.getLongitude());
        apiService.submitIssue(issue).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (getContext() == null) return;

                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Report submitted successfully!", Toast.LENGTH_SHORT).show();
                    resetForm();
                } else {
                    Toast.makeText(getContext(), "Failed to submit report. Code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void resetForm() {
        issueTitle.setText("");
        issueDescription.setText("");
        issuePhoto.setImageURI(null);
        locationText.setText("No location selected");
        selectedPhotoUri = null;
        lastLocation = null;
    }
}
