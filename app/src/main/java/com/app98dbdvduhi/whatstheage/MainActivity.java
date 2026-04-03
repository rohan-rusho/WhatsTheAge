package com.app98dbdvduhi.whatstheage;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextMonth, editTextYear;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextMonth = findViewById(R.id.editTextMonth);
        editTextYear = findViewById(R.id.editTextYear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Age will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAge();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateAge() {
        String monthStr = editTextMonth.getText().toString().trim();
        String yearStr = editTextYear.getText().toString().trim();

        if (monthStr.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Enter both birth month and year.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int birthMonth = Integer.parseInt(monthStr);
            int birthYear = Integer.parseInt(yearStr);

            if (birthMonth < 1 || birthMonth > 12 || birthYear < 1900) {
                Toast.makeText(this, "Enter a valid month (1-12) and year.", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar now = Calendar.getInstance();
            int currYear = now.get(Calendar.YEAR);
            int currMonth = now.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based

            int yearDiff = currYear - birthYear;
            int monthDiff = currMonth - birthMonth;

            if (monthDiff < 0) {
                yearDiff--;
                monthDiff += 12;
            }
            if (yearDiff < 0) {
                Toast.makeText(this, "Birth date cannot be in the future.", Toast.LENGTH_SHORT).show();
                return;
            }

            resultText = String.format("Current age: %d years, %d months", yearDiff, monthDiff);
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WhatsTheAge Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextMonth.setText("");
        editTextYear.setText("");
        resultText = "";
        textResult.setText("Age will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}