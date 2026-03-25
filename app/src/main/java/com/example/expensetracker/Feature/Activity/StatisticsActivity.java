package com.example.expensetracker.Feature.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private LineChart lineChart;
    private ImageView buttonBack;
    private TextView textPeriod;
    private DatabaseHelper dbHelper;
    private int currentUserId = -1;
    private String selectedPeriod = "month";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupChart();
        loadChartData();
        setupPeriodSelector();
    }

    private void initViews() {
        lineChart = findViewById(R.id.line_chart);
        buttonBack = findViewById(R.id.button_back);
        textPeriod = findViewById(R.id.text_period);

        buttonBack.setOnClickListener(v -> finish());
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setBackgroundColor(getResources().getColor(R.color.white, null));
        
        lineChart.setExtraOffsets(20f, 20f, 30f, 30f);
        lineChart.setViewPortOffsets(0f, 0f, 0f, 0f);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);
        xAxis.setAvoidFirstLastClipping(true);
        xAxis.setSpaceMin(0.5f);
        xAxis.setSpaceMax(0.5f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatXAxisLabel((int) value);
            }
        });

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setSpaceTop(10f);
        leftAxis.setSpaceBottom(10f);
        leftAxis.setGranularity(1f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
                numberFormat.setMaximumFractionDigits(1);
                if (value >= 1000000) {
                    return numberFormat.format(value / 1000000) + "M";
                } else if (value >= 1000) {
                    return numberFormat.format(value / 1000) + "K";
                }
                return numberFormat.format(value);
            }
        });

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(true);
        lineChart.setExtraBottomOffset(20f);
        lineChart.setExtraTopOffset(20f);
        lineChart.setExtraLeftOffset(15f);
        lineChart.setExtraRightOffset(15f);
    }

    private void setupPeriodSelector() {
        TextView segmentDay = findViewById(R.id.segment_day);
        TextView segmentWeek = findViewById(R.id.segment_week);
        TextView segmentMonth = findViewById(R.id.segment_month);
        TextView segmentYear = findViewById(R.id.segment_year);

        segmentDay.setOnClickListener(v -> selectPeriod("day"));
        segmentWeek.setOnClickListener(v -> selectPeriod("week"));
        segmentMonth.setOnClickListener(v -> selectPeriod("month"));
        segmentYear.setOnClickListener(v -> selectPeriod("year"));

        updatePeriodSelectorUI("month");
    }

    private void selectPeriod(String period) {
        selectedPeriod = period;
        updatePeriodSelectorUI(period);
        loadChartData();
    }

    private void updatePeriodSelectorUI(String selectedPeriod) {
        TextView segmentDay = findViewById(R.id.segment_day);
        TextView segmentWeek = findViewById(R.id.segment_week);
        TextView segmentMonth = findViewById(R.id.segment_month);
        TextView segmentYear = findViewById(R.id.segment_year);

        resetSegment(segmentDay);
        resetSegment(segmentWeek);
        resetSegment(segmentMonth);
        resetSegment(segmentYear);

        switch (selectedPeriod) {
            case "day":
                highlightSegment(segmentDay);
                break;
            case "week":
                highlightSegment(segmentWeek);
                break;
            case "month":
                highlightSegment(segmentMonth);
                break;
            case "year":
                highlightSegment(segmentYear);
                break;
        }
    }

    private void resetSegment(TextView segment) {
        segment.setBackgroundResource(R.drawable.segment_item_background);
        segment.setTextColor(getResources().getColor(R.color.text_secondary, null));
    }

    private void highlightSegment(TextView segment) {
        segment.setBackgroundResource(R.drawable.segment_item_selected);
        segment.setTextColor(getResources().getColor(R.color.white, null));
    }

    private void loadChartData() {
        ArrayList<ExpenseItemModel> allItems = dbHelper.getAllExpenseItems(currentUserId);
        if (allItems == null || allItems.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        Map<String, Float> expenseByPeriod = new HashMap<>();
        Calendar now = Calendar.getInstance();
        List<String> allPeriods = generateAllPeriods(selectedPeriod, now);

        for (String periodKey : allPeriods) {
            expenseByPeriod.put(periodKey, 0f);
        }

        for (ExpenseItemModel item : allItems) {
            try {
                Date expenseDate = dateFormat.parse(item.getDate());
                if (expenseDate == null) continue;

                Calendar expenseCal = Calendar.getInstance();
                expenseCal.setTime(expenseDate);

                String periodKey = getPeriodKey(expenseCal, selectedPeriod);

                if (periodKey != null && expenseByPeriod.containsKey(periodKey)) {
                    float amount = expenseByPeriod.get(periodKey);
                    expenseByPeriod.put(periodKey, amount + item.getAmount());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(expenseByPeriod.keySet());
        Collections.sort(labels);

        for (int i = 0; i < labels.size(); i++) {
            entries.add(new Entry(i, expenseByPeriod.get(labels.get(i))));
        }

        if (entries.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Chi tiêu");
        dataSet.setColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setCircleColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(getResources().getColor(R.color.text_secondary, null));
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(getResources().getColor(R.color.expense_red, null));
        dataSet.setFillAlpha(50);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
                return numberFormat.format(value);
            }
        });

        ArrayList<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(dataSet);

        LineData lineData = new LineData(dataSets);
        lineChart.setData(lineData);
        lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return formatPeriodLabel(labels.get(index), selectedPeriod);
                }
                return "";
            }
        });
        
        lineChart.fitScreen();
        lineChart.notifyDataSetChanged();
        lineChart.invalidate();
    }

    private String getPeriodKey(Calendar cal, String period) {
        switch (period) {
            case "day":
                return dateFormat.format(cal.getTime());
            case "week":
                return getWeekKey(cal);
            case "month":
                return String.format(Locale.getDefault(), "%04d-%02d",
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
            case "year":
                return String.valueOf(cal.get(Calendar.YEAR));
            default:
                return null;
        }
    }

    private String getWeekKey(Calendar cal) {
        Calendar weekStart = (Calendar) cal.clone();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int mondayOffset = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        weekStart.add(Calendar.DAY_OF_MONTH, -mondayOffset);

        int year = weekStart.get(Calendar.YEAR);
        int weekOfYear = weekStart.get(Calendar.WEEK_OF_YEAR);

        if (weekOfYear == 1 && weekStart.get(Calendar.MONTH) == Calendar.DECEMBER) {
            year++;
        }

        return String.format(Locale.getDefault(), "%04d-W%02d", year, weekOfYear);
    }

    private List<String> generateAllPeriods(String period, Calendar now) {
        List<String> periods = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        switch (period) {
            case "day":
                for (int i = 6; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.DAY_OF_MONTH, -i);
                    periods.add(dateFormat.format(cal.getTime()));
                }
                break;
            case "week":
                for (int i = 7; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.WEEK_OF_YEAR, -i);
                    periods.add(getWeekKey(cal));
                }
                break;
            case "month":
                for (int i = 11; i >= 0; i--) {
                    cal.setTime(now.getTime());
                    cal.add(Calendar.MONTH, -i);
                    periods.add(String.format(Locale.getDefault(), "%04d-%02d",
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1));
                }
                break;
            case "year":
                int currentYear = now.get(Calendar.YEAR);
                for (int i = 4; i >= 0; i--) {
                    periods.add(String.valueOf(currentYear - i));
                }
                break;
        }
        return periods;
    }

    private String formatPeriodLabel(String periodKey, String period) {
        try {
            switch (period) {
                case "day":
                    Date date = dateFormat.parse(periodKey);
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                    return displayFormat.format(date);
                case "week":
                    return "Tuần " + periodKey.substring(periodKey.indexOf("W") + 1);
                case "month":
                    String[] parts = periodKey.split("-");
                    return parts[1] + "/" + parts[0];
                case "year":
                    return periodKey;
                default:
                    return periodKey;
            }
        } catch (Exception e) {
            return periodKey;
        }
    }

    private String formatXAxisLabel(int index) {
        return "";
    }
}

