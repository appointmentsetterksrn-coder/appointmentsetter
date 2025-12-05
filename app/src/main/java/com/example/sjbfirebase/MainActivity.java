package com.example.sjbfirebase;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText edtBrgyId, edtLastName, edtFirstName, edtPurpose, edtContact, edtDate, edtTime;
    Button btnSave, btnSearch, btnUpdate, btnDelete;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        // MATCH THE IDs FROM XML
        edtBrgyId = findViewById(R.id.edtBrgyId);
        edtLastName = findViewById(R.id.edtLastName);
        edtFirstName = findViewById(R.id.edtFirstName);
        edtPurpose = findViewById(R.id.edtPurpose);
        edtContact = findViewById(R.id.edtContact);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);

        btnSave = findViewById(R.id.btnSave);
        btnSearch = findViewById(R.id.btnSearch);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        // DATE PICKER
        edtDate.setOnClickListener(v -> showDatePicker());

        // TIME PICKER
        edtTime.setOnClickListener(v -> showTimePicker());

        // SAVE
        btnSave.setOnClickListener(v -> saveData());

        // SEARCH BY BRGY ID
        btnSearch.setOnClickListener(v -> searchData());

        // UPDATE
        btnUpdate.setOnClickListener(v -> updateData());

        // DELETE
        btnDelete.setOnClickListener(v -> deleteData());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (DatePicker view, int y, int m, int d) -> edtDate.setText((m + 1) + "/" + d + "/" + y),
                year, month, day);
        dialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (TimePicker view, int h, int m) -> edtTime.setText(h + ":" + String.format("%02d", m)),
                hour, minute, true);
        timePickerDialog.show();
    }

    private boolean validateInputs() {
        if (edtBrgyId.getText().toString().isEmpty()) {
            edtBrgyId.setError("Barangay ID required");
            return false;
        }
        if (edtLastName.getText().toString().isEmpty()) {
            edtLastName.setError("Last name required");
            return false;
        }
        if (edtFirstName.getText().toString().isEmpty()) {
            edtFirstName.setError("First name required");
            return false;
        }
        if (edtContact.getText().toString().length() != 11) {
            edtContact.setError("Contact must be 11 digits");
            return false;
        }
        if (edtDate.getText().toString().isEmpty()) {
            edtDate.setError("Select a date");
            return false;
        }
        if (edtTime.getText().toString().isEmpty()) {
            edtTime.setError("Select a time");
            return false;
        }
        return true;
    }

    private void saveData() {
        if (!validateInputs()) return;

        String id = edtBrgyId.getText().toString();

        Map<String, Object> data = new HashMap<>();
        data.put("LastName", edtLastName.getText().toString());
        data.put("FirstName", edtFirstName.getText().toString());
        data.put("Purpose", edtPurpose.getText().toString());
        data.put("Contact", edtContact.getText().toString());
        data.put("Date", edtDate.getText().toString());
        data.put("Time", edtTime.getText().toString());

        db.collection("appointments").document(id)
                .set(data)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e, Toast.LENGTH_SHORT).show());
    }

    private void searchData() {
        String id = edtBrgyId.getText().toString();
        if (id.isEmpty()) {
            edtBrgyId.setError("Enter Barangay ID to search");
            return;
        }

        db.collection("appointments").document(id).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        edtLastName.setText(documentSnapshot.getString("LastName"));
                        edtFirstName.setText(documentSnapshot.getString("FirstName"));
                        edtPurpose.setText(documentSnapshot.getString("Purpose"));
                        edtContact.setText(documentSnapshot.getString("Contact"));
                        edtDate.setText(documentSnapshot.getString("Date"));
                        edtTime.setText(documentSnapshot.getString("Time"));
                        Toast.makeText(this, "Record Found!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No record found!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateData() {
        saveData(); // works the same as save()
    }

    private void deleteData() {
        String id = edtBrgyId.getText().toString();

        db.collection("appointments").document(id)
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show());
    }
}
