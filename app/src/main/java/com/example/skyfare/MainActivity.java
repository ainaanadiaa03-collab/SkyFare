package com.example.skyfare;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import android.content.Intent;
import android.net.Uri;
import android.view.*;

public class MainActivity extends AppCompatActivity {
    EditText weight, rate;
    RadioButton business;
    TextView result;
    boolean info = false;
    static final String URL = "https://github.com/ainaanadiaa03-collab/SkyFare";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        form();
    }

    void form() {
        info = false;
        setContentView(R.layout.activity_main);
        weight = findViewById(R.id.edtWeight);
        rate = findViewById(R.id.edtRate);
        business = findViewById(R.id.rbBusiness);
        result = findViewById(R.id.txtResult);
        Button calculate = findViewById(R.id.btnCalculate);
        calculate.setOnClickListener(v -> calculateFee());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int padding = Math.round(24 * getResources().getDisplayMetrics().density);

            v.setPadding(
                    systemBars.left + padding,
                    systemBars.top + padding,
                    systemBars.right + padding,
                    systemBars.bottom + padding
            );
            return insets;
        });
    }
    BigDecimal read(EditText field) {
        try {
            BigDecimal n = new BigDecimal(field.getText().toString().trim());
            if (n.signum() >= 0) return n;
        } catch (NumberFormatException ignored) {
            // A blank field or an incomplete decimal needs correction.
        }
        field.setError("Enter zero or a positive number, e.g. 12.5");
        field.requestFocus();
        return null;
    }

    String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    void calculateFee() {
        result.setText("");
        BigDecimal kg = read(weight);
        if (kg == null) return;
        BigDecimal price = read(rate);
        if (price == null) return;
        BigDecimal limit = BigDecimal.valueOf(business.isChecked() ? 40 : 20);
        BigDecimal excess = kg.subtract(limit).max(BigDecimal.ZERO);
        BigDecimal fee = excess.multiply(price);
        BigDecimal total = fee.multiply(new BigDecimal("1.08"));

        result.setText("Excess weight: " + excess.stripTrailingZeros().toPlainString()
                + " kg\nExcess charge: RM " + money(fee)
                + "\nTotal payable: RM " + money(total));
    }

    void about() {
        info = true;
        setContentView(R.layout.activity_about);

        TextView projectUrl = findViewById(R.id.txtProjectUrl);
        projectUrl.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(URL))));
        Button back = findViewById(R.id.btnBack);
        back.setOnClickListener(v -> form());
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("About");
        menu.add("Share");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if ("About".contentEquals(item.getTitle())) {
            about();
            return true;
        }

        if ("Share".contentEquals(item.getTitle())) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                    "Check out SkyFare - Excess Baggage Calculator!\n" + URL);
            startActivity(Intent.createChooser(share, "Share SkyFare"));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}