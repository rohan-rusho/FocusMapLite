package com.mashaweer_deliveryapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasks, editTextBlocks;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextBlocks = findViewById(R.id.editTextBlocks);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateMapping3Lines();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateMapping3Lines() {
        String tasksStr = editTextTasks.getText().toString().trim();
        String blocksStr = editTextBlocks.getText().toString().trim();

        if (tasksStr.isEmpty() || blocksStr.isEmpty()) {
            Toast.makeText(this, "Enter both tasks and focus blocks.", Toast.LENGTH_SHORT).show();
            return;
        }

        int tasks, blocks;
        try {
            tasks = Integer.parseInt(tasksStr);
            blocks = Integer.parseInt(blocksStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for both tasks and blocks.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tasks <= 0 || blocks <= 0) {
            resultText = "Tasks and blocks must be positive.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        int perBlock = tasks / blocks;
        int extra = tasks % blocks;
        StringBuilder sb = new StringBuilder();
        sb.append("Best mapping strategy:\n");
        sb.append("- ").append(blocks - extra).append(" block");
        if ((blocks - extra) > 1) sb.append("s");
        sb.append(" × ").append(perBlock).append(" tasks\n");
        if (extra > 0) {
            sb.append("- ").append(extra).append(" block");
            if (extra > 1) sb.append("s");
            sb.append(" × ").append(perBlock + 1).append(" tasks\n");
        }
        sb.append("- Each block: ").append(perBlock).append(" or ").append(perBlock + (extra > 0 ? 1 : 0)).append(" tasks");

        resultText = sb.toString().trim();
        textResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusMapLite Result", resultText);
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
        editTextTasks.setText("");
        editTextBlocks.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}