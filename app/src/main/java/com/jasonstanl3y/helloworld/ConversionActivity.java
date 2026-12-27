package com.jasonstanl3y.helloworld;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.util.Locale;

public class ConversionActivity extends BaseActivity {
    private EditText edtConversionResult;
    private EditText edtResultFrom;
    private TextView txtFromConvert;
    private TextView txtToConvert;
    private String[] items;

    // Keep this order aligned with ConversionEngine.
    private static final int[] CONVERSION_LABELS = {
        R.string.inchesToCentimeters,
        R.string.centimetersToInches,
        R.string.milimetersToCentimeters,
        R.string.metersToFeet,
        R.string.feetToYards,
        R.string.yardsToMeters,
        R.string.yardsToFeet,
        R.string.feetToMiles,
        R.string.milesToFeet,
        R.string.milesToKilometers,
        R.string.kilometersToMiles,
        R.string.fahrenheitToCelsius,
        R.string.celsiusToFahrenheit,
        R.string.pintsToCups,
        R.string.quartsToPints,
        R.string.gallonsToQuarts,
        R.string.cupsToGallons,
        R.string.kilogramsToPounds,
        R.string.poundsToKilograms,
        R.string.ouncesToPounds,
        R.string.litersToOunces,
        R.string.teaspoonsToTablespoon,
        R.string.tonsToPounds,
        R.string.pecksToBushels,
        R.string.hoursToDays,
        R.string.daysToWeeks,
        R.string.weeksToMonths,
        R.string.monthsToYears,
        R.string.decadesToYears,
        R.string.centuriesToYears,
        R.string.fpsToMps,
        R.string.mpsToFps,
        R.string.cubicMeterToCubicFoot,
        R.string.cubicCentimeterToCubicInch,
        R.string.gigapascalToPSI,
        R.string.millibarToPascal,
        R.string.inHgTokPa,
        R.string.secondsToMinutes,
        R.string.minutesToHours,
        R.string.kelvinToCelsius
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversion);
        setTitle(R.string.conversions);

        edtConversionResult = findViewById(R.id.edtResultTo);
        edtResultFrom = findViewById(R.id.edtResultFrom);
        txtFromConvert = findViewById(R.id.txtFromConvert);
        txtToConvert = findViewById(R.id.txtToConvert);
        edtConversionResult.setKeyListener(null);
        txtFromConvert.setText("");
        txtToConvert.setText("");

        items = new String[CONVERSION_LABELS.length];
        for (int i = 0; i < items.length; i++) {
            items[i] = getString(CONVERSION_LABELS[i]);
        }

        if (savedInstanceState == null) {
            // The calculator result is the input to the conversion, not the output.
            String incoming = getIntent().getStringExtra("RESULT");
            if (incoming != null && !incoming.trim().isEmpty()) {
                try {
                    Locale locale = Locale.getDefault();
                    edtResultFrom.setText(ConversionEngine.format(ConversionEngine.parseInput(incoming, locale), locale));
                } catch (IllegalArgumentException e) {
                    edtResultFrom.setError(getString(R.string.invalidConversionInput));
                }
            }
        }

        ListView listView = findViewById(R.id.listView);
        listView.setAdapter(new ArrayAdapter<String>(this, R.layout.activity_listview, items));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                performCalculation(position);
            }
        });
    }

    private void performCalculation(int position) {
        if (position < 0 || position >= items.length) return;
        String[] labels = ConversionEngine.splitLabels(items[position], getString(R.string.toSplit));
        txtFromConvert.setText(labels[0]);
        txtToConvert.setText(labels[1]);

        try {
            Locale locale = Locale.getDefault();
            double input = ConversionEngine.parseInput(edtResultFrom.getText().toString(), locale);
            double result = ConversionEngine.convert(position, input);
            edtConversionResult.setText(ConversionEngine.format(result, locale));
            edtResultFrom.setError(null);
        } catch (IllegalArgumentException e) {
            edtConversionResult.setText("");
            edtResultFrom.setError(getString(R.string.invalidConversionInput));
        }
    }

    public void calcButtonOnClick(View v) {
        startActivity(new Intent(this, MainActivity.class));
    }
}
