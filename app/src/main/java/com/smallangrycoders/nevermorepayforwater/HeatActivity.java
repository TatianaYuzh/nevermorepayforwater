package com.smallangrycoders.nevermorepayforwater;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import android.widget.AdapterView;
import android.widget.Toast;

public class HeatActivity extends AppCompatActivity {

    DBCities db;
    EditText etDate, etRad, etWater, etVolume;
    Button butAdd;
    ListView lv;
    TextView tvSummary;
    EditText etAvgVolume;
    EditText etFilterMonth;
    Button butFilter, butExport;
    ArrayList<StHeat> currentDisplayed = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_heat);
        db = new DBCities(this);

        // Enable Up button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Учет тепла");
        }

        etDate = findViewById(R.id.etDate);
        etRad = findViewById(R.id.etRadTemp);
        etWater = findViewById(R.id.etWaterTemp);
        etVolume = findViewById(R.id.etVolume);
        etAvgVolume = findViewById(R.id.etAvgVolume);
        butAdd = findViewById(R.id.butAddHeat);
        lv = findViewById(R.id.lvHeatEntries);
        tvSummary = findViewById(R.id.tvHeatSummary);
    etFilterMonth = findViewById(R.id.etFilterMonth);
    butFilter = findViewById(R.id.butFilter);
    butExport = findViewById(R.id.butExport);

        // default date = today
        etDate.setText(LocalDate.now().format(DateTimeFormatter.ISO_DATE));

        butAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String date = etDate.getText().toString().trim();
                double rad = parseDoubleSafe(etRad.getText().toString());
                double water = parseDoubleSafe(etWater.getText().toString());
                Double vol = null;
                String volS = etVolume.getText().toString().trim();
                if (!volS.isEmpty()) vol = parseDoubleSafe(volS);

                db.insertHeat(date, rad, water, vol);
                refreshList();
            }
        });

        // "Очистить" удалён, чтобы избежать случайного удаления всех записей.

        // Long click on item -> show confirmation dialog and delete that entry
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= currentDisplayed.size()) return true;
                StHeat h = currentDisplayed.get(position);
                android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(HeatActivity.this);
                b.setTitle("Удалить запись");
                String msg = "Дата: " + h.getIsoDate() + "\n" +
                        "Батарея: " + h.getRadiatorTemp() + "°C\n" +
                        "Вода: " + h.getWaterTemp() + "°C\n" +
                        "Объём: " + (h.getVolumeLiters()==null?"-":h.getVolumeLiters()+" L");
                b.setMessage(msg);
                b.setPositiveButton("Удалить", (dialog, which) -> {
                    db.deleteHeat(h.getId());
                    refreshList();
                });
                b.setNegativeButton("Отмена", null);
                b.show();
                return true;
            }
        });

        butFilter.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                String mm = etFilterMonth.getText().toString().trim();
                if (mm.isEmpty()){
                    refreshList();
                } else if (mm.length()==7 && mm.charAt(4)=='-'){
                    refreshListFiltered(mm);
                } else {
                    Toast.makeText(HeatActivity.this, "Введите месяц в формате YYYY-MM или оставьте пустым для всех записей", Toast.LENGTH_SHORT).show();
                }
            }
        });

        butExport.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                exportCsv();
            }
        });


        refreshList();
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private double parseDoubleSafe(String s){
        try { return Double.parseDouble(s); } catch (Exception e){ return 0.0; }
    }

    private void refreshList(){
        ArrayList<StHeat> list = db.selectHeatAll();
        currentDisplayed.clear();
        currentDisplayed.addAll(list);
        ArrayList<String> items = new ArrayList<>();
        double totalKcal = 0.0;
        double avgVol = parseDoubleSafe(etAvgVolume.getText().toString());
        for (StHeat h: list){
            String volStr = h.getVolumeLiters()==null?"(нет)":String.format("%.1f L", h.getVolumeLiters());
            String line = String.format("%s — Батарея: %.1f°C, Вода: %.1f°C, Объём: %s", h.getIsoDate(), h.getRadiatorTemp(), h.getWaterTemp(), volStr);
            items.add(line);
            double vol = (h.getVolumeLiters()==null)?avgVol:h.getVolumeLiters();
            if (vol>0) { totalKcal += (h.getRadiatorTemp()-h.getWaterTemp())*vol; }
        }

        tvSummary.setText("Суммарно ккал (учтены записи с объёмом/средним): " + String.format("%.2f", totalKcal));
        android.widget.ArrayAdapter<String> aa = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lv.setAdapter(aa);
    }

    private void refreshListFiltered(String yyyyMM){
        ArrayList<StHeat> list = db.selectHeatByMonth(yyyyMM);
        currentDisplayed.clear();
        currentDisplayed.addAll(list);
        ArrayList<String> items = new ArrayList<>();
        double totalKcal = 0.0;
        double avgVol = parseDoubleSafe(etAvgVolume.getText().toString());
        for (StHeat h: list){
            String volStr = h.getVolumeLiters()==null?"(нет)":String.format("%.1f L", h.getVolumeLiters());
            String line = String.format("%s — Батарея: %.1f°C, Вода: %.1f°C, Объём: %s", h.getIsoDate(), h.getRadiatorTemp(), h.getWaterTemp(), volStr);
            items.add(line);
            double vol = (h.getVolumeLiters()==null)?avgVol:h.getVolumeLiters();
            if (vol>0) { totalKcal += (h.getRadiatorTemp()-h.getWaterTemp())*vol; }
        }
        tvSummary.setText("Суммарно ккал (учтены записи за " + yyyyMM + "): " + String.format("%.2f", totalKcal) + " (kcal)");
        android.widget.ArrayAdapter<String> aa = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lv.setAdapter(aa);
    }

    private void exportCsv(){
        try{
            ArrayList<StHeat> list = db.selectHeatAll();
            File out = new File(getFilesDir(), "heat_export.csv");
            FileOutputStream fos = new FileOutputStream(out);
            OutputStreamWriter w = new OutputStreamWriter(fos, "UTF-8");
            w.write("date,rad_temp,water_temp,volume_l,kcal\n");
            double avgVol = parseDoubleSafe(etAvgVolume.getText().toString());
            for (StHeat h: list){
                double vol = (h.getVolumeLiters()==null)?avgVol:h.getVolumeLiters()==null?0.0:h.getVolumeLiters();
                double kcal = vol>0 ? (h.getRadiatorTemp()-h.getWaterTemp())*vol : 0.0;
                w.write(String.format("%s,%.2f,%.2f,%.2f,%.2f\n", h.getIsoDate(), h.getRadiatorTemp(), h.getWaterTemp(), vol, kcal));
            }
            w.flush(); w.close(); fos.close();
            Toast.makeText(this, "CSV сохранён: " + out.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e){
            Toast.makeText(this, "Ошибка экспорта: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    
}
