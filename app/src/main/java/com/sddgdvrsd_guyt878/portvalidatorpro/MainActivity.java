package com.sddgdvrsd_guyt878.portvalidatorpro;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextPort, editTextRange;
    private AppCompatButton btnValidate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPort = findViewById(R.id.editTextPort);
        editTextRange = findViewById(R.id.editTextRange);
        btnValidate = findViewById(R.id.btnValidate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Validation will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnValidate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validatePort();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void validatePort() {
        String portStr = editTextPort.getText().toString().trim();
        String rangeStr = editTextRange.getText().toString().trim();

        if (portStr.isEmpty() || rangeStr.isEmpty()) {
            Toast.makeText(this, "Enter both port and range.", Toast.LENGTH_SHORT).show();
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (Exception e) {
            textResult.setText("Invalid port value.");
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        // Parse range (format "min-max")
        int min = 0, max = 65535;
        String[] rangeParts = rangeStr.replaceAll("\\s+", "").split("-");
        if (rangeParts.length == 2) {
            try {
                min = Integer.parseInt(rangeParts[0]);
                max = Integer.parseInt(rangeParts[1]);
            } catch (Exception e) {
                textResult.setText("Invalid range format. Try e.g. 1024-49151");
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
                return;
            }
        } else {
            textResult.setText("Invalid range format. Use e.g. 1024-49151");
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        if (min > max || min < 0 || max > 65535) {
            textResult.setText("Invalid range: should be within 0-65535");
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        if (port >= min && port <= max) {
            resultText = "VALID port!";
        } else {
            resultText = "INVALID port.\nMust be between " + min + " and " + max + ".";
        }
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PortValidatorPro Result", resultText);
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
        editTextPort.setText("");
        editTextRange.setText("");
        resultText = "";
        textResult.setText("Validation will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}