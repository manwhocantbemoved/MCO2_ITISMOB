package com.example.taskease;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InsightsActivity extends AppCompatActivity {

    // this is for how many rows the Completion History shows
    private static final int HISTORY_LIMIT = 10;

    // this is for the Firebase listener so we can stop it when the screen closes
    private ValueEventListener tasksListener;

    // this is for the views on the Insights screen
    private View cardEmpty, layoutContent;
    private TextView tvCompletedCount, tvTotalFocus, tvAccuracy;
    private TextView tvEstimatePercent, tvEstimateLabel, tvEstimateMessage;
    private CircularProgressIndicator progressEstimate;
    private LinearLayout layoutCategoryBars, layoutDaily, layoutHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_insights);

        // this is for keeping the screen clear of the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // this is for finding every view on the screen
        cardEmpty = findViewById(R.id.cardEmpty);
        layoutContent = findViewById(R.id.layoutContent);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvTotalFocus = findViewById(R.id.tvTotalFocus);
        tvAccuracy = findViewById(R.id.tvAccuracy);
        tvEstimatePercent = findViewById(R.id.tvEstimatePercent);
        tvEstimateLabel = findViewById(R.id.tvEstimateLabel);
        tvEstimateMessage = findViewById(R.id.tvEstimateMessage);
        progressEstimate = findViewById(R.id.progressEstimate);
        layoutCategoryBars = findViewById(R.id.layoutCategoryBars);
        layoutDaily = findViewById(R.id.layoutDaily);
        layoutHistory = findViewById(R.id.layoutHistory);

        // this is for the bottom navigation bar
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_insights);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home)
                startActivity(new Intent(InsightsActivity.this, MainActivity.class));
            else if (id == R.id.nav_focus)
                startActivity(new Intent(InsightsActivity.this, FocusActivity.class));
            else if (id == R.id.nav_automate)
                startActivity(new Intent(InsightsActivity.this, SettingsActivity.class));
            else if (id == R.id.nav_profile)
                startActivity(new Intent(InsightsActivity.this, ProfileActivity.class));
            return true;
        });

        // this is for loading tasks from Firebase and rebuilding the insights whenever they change
        tasksListener = DBManager.getInstance().listenTasks(this::showInsights);
    }

    // this is for stopping the Firebase listener when the screen closes
    @Override
    protected void onDestroy() {
        super.onDestroy();
        DBManager.getInstance().stopListening(tasksListener);
    }

    // this is for turning the task list into all the numbers and bars on the screen
    private void showInsights(List<TaskItem> tasks) {
        // this is for keeping only completed tasks that have a real time saved
        List<TaskItem> done = new ArrayList<>();
        for (TaskItem t : tasks) {
            if ("completed".equals(t.status) && t.actualMinutes > 0 && t.duration > 0)
                done.add(t);
        }

        // this is for showing the empty card when nothing is completed yet
        if (done.isEmpty()) {
            cardEmpty.setVisibility(View.VISIBLE);
            layoutContent.setVisibility(View.GONE);
            return;
        }
        cardEmpty.setVisibility(View.GONE);
        layoutContent.setVisibility(View.VISIBLE);

        // this is for sorting newest first by completedAt
        done.sort((a, b) -> Long.compare(b.completedAt, a.completedAt));

        showSummary(done);
        showCategoryBars(done);
        showEstimation(done);
        showDaily(done);
        showHistory(done);
    }

    // this is for the summary row (tasks completed, total focus time, average accuracy)
    private void showSummary(List<TaskItem> done) {
        int totalActual = 0;
        int accuracySum = 0;
        for (TaskItem t : done) {
            totalActual += t.actualMinutes;
            accuracySum += accuracy(t.duration, t.actualMinutes);
        }
        tvCompletedCount.setText(String.valueOf(done.size()));
        tvTotalFocus.setText(formatMinutes(totalActual));
        tvAccuracy.setText((accuracySum / done.size()) + "%");
    }

    // this is for the Productivity Log bars (estimated vs actual minutes per category)
    private void showCategoryBars(List<TaskItem> done) {
        layoutCategoryBars.removeAllViews();

        // this is for adding up estimated and actual minutes for each category
        Map<String, int[]> totals = new LinkedHashMap<>();
        for (TaskItem t : done) {
            String cat = categoryName(t);
            int[] pair = totals.get(cat);
            if (pair == null) {
                pair = new int[]{0, 0};
                totals.put(cat, pair);
            }
            pair[0] += t.duration;
            pair[1] += t.actualMinutes;
        }

        // this is for finding the biggest number so every bar is scaled against it
        int max = 1;
        for (int[] pair : totals.values()) max = Math.max(max, Math.max(pair[0], pair[1]));

        // this is for adding a label, a light "estimated" bar, and a solid "actual" bar per category
        for (Map.Entry<String, int[]> e : totals.entrySet()) {
            String cat = e.getKey();
            int est = e.getValue()[0];
            int actual = e.getValue()[1];
            int color = categoryColor(cat);

            TextView label = makeText(cat + "  ·  Est " + formatMinutes(est)
                    + " / Actual " + formatMinutes(actual), 14, "#1F2937", true);
            label.setPadding(0, dp(8), 0, dp(4));
            layoutCategoryBars.addView(label);

            layoutCategoryBars.addView(makeBar(est * 100 / max, lighten(color), dp(10)));
            View gap = new View(this);
            gap.setLayoutParams(new LinearLayout.LayoutParams(1, dp(4)));
            layoutCategoryBars.addView(gap);
            layoutCategoryBars.addView(makeBar(actual * 100 / max, color, dp(10)));
        }
    }

    // this is for the Estimation card (are tasks taking longer or shorter than planned)
    private void showEstimation(List<TaskItem> done) {
        int totalEst = 0, totalActual = 0;
        for (TaskItem t : done) {
            totalEst += t.duration;
            totalActual += t.actualMinutes;
        }

        // this is for the overall difference (positive means tasks took longer than planned)
        int diff = Math.round((totalActual - totalEst) * 100f / totalEst);
        int shown = Math.min(100, Math.abs(diff));
        tvEstimatePercent.setText(Math.abs(diff) + "%");
        progressEstimate.setProgress(shown);

        // this is for the label and its color
        if (diff > 5) {
            tvEstimateLabel.setText("Underestimated");
            tvEstimateLabel.setTextColor(Color.parseColor("#D97706"));
        } else if (diff < -5) {
            tvEstimateLabel.setText("Overestimated");
            tvEstimateLabel.setTextColor(Color.parseColor("#3B82F6"));
        } else {
            tvEstimateLabel.setText("On target");
            tvEstimateLabel.setTextColor(getColor(R.color.brand_primary));
        }

        // this is for finding the category where the estimate is the most off
        Map<String, int[]> totals = new LinkedHashMap<>();
        for (TaskItem t : done) {
            String cat = categoryName(t);
            int[] pair = totals.get(cat);
            if (pair == null) {
                pair = new int[]{0, 0};
                totals.put(cat, pair);
            }
            pair[0] += t.duration;
            pair[1] += t.actualMinutes;
        }
        String worstCat = null;
        int worstDiff = 0;
        for (Map.Entry<String, int[]> e : totals.entrySet()) {
            int est = e.getValue()[0];
            int d = Math.round((e.getValue()[1] - est) * 100f / est);
            if (Math.abs(d) > Math.abs(worstDiff)) {
                worstDiff = d;
                worstCat = e.getKey();
            }
        }

        // this is for the tip message under the card
        if (worstCat == null || Math.abs(worstDiff) <= 5) {
            tvEstimateMessage.setText("Your estimates match your real focus time. Nice!");
        } else if (worstDiff > 0) {
            tvEstimateMessage.setText("You tend to underestimate " + worstCat
                    + " tasks by about " + worstDiff + "%. Try adding a buffer.");
        } else {
            tvEstimateMessage.setText("You finish " + worstCat + " tasks about "
                    + Math.abs(worstDiff) + "% faster than planned.");
        }
    }

    // this is for the Daily Productivity chart (minutes focused in the last 7 days)
    private void showDaily(List<TaskItem> done) {
        layoutDaily.removeAllViews();

        // this is for building the last 7 days, oldest on the left
        int[] minutes = new int[7];
        String[] labels = new String[7];
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        Calendar today = startOfDay(System.currentTimeMillis());

        for (int i = 0; i < 7; i++) {
            Calendar day = (Calendar) today.clone();
            day.add(Calendar.DAY_OF_YEAR, i - 6);
            labels[i] = dayFormat.format(day.getTime());
        }

        // this is for adding each task's minutes to the day it was completed
        for (TaskItem t : done) {
            if (t.completedAt == 0) continue;
            long daysAgo = (today.getTimeInMillis() - startOfDay(t.completedAt).getTimeInMillis())
                    / (24L * 60 * 60 * 1000);
            if (daysAgo >= 0 && daysAgo < 7) minutes[6 - (int) daysAgo] += t.actualMinutes;
        }

        // this is for building one column (value, bar, day name) for each day
        int max = 1;
        for (int m : minutes) max = Math.max(max, m);

        int chartHeight = dp(100);
        for (int i = 0; i < 7; i++) {
            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(0,
                    chartHeight + dp(40), 1f);
            column.setLayoutParams(colParams);

            TextView value = makeText(minutes[i] > 0 ? minutes[i] + "m" : "", 11, "#6B7280", false);
            value.setGravity(Gravity.CENTER);
            column.addView(value);

            View bar = new View(this);
            int barHeight = Math.max(dp(4), minutes[i] * chartHeight / max);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(dp(18), barHeight);
            bar.setLayoutParams(barParams);
            bar.setBackground(rounded(minutes[i] > 0
                    ? getColor(R.color.brand_primary) : Color.parseColor("#E5E7EB")));
            column.addView(bar);

            TextView day = makeText(labels[i], 12, i == 6 ? "#1F2937" : "#6B7280", i == 6);
            day.setGravity(Gravity.CENTER);
            day.setPadding(0, dp(4), 0, 0);
            column.addView(day);

            layoutDaily.addView(column);
        }
    }

    // this is for the Completion History list (newest first)
    private void showHistory(List<TaskItem> done) {
        layoutHistory.removeAllViews();

        int count = Math.min(HISTORY_LIMIT, done.size());
        for (int i = 0; i < count; i++) {
            TaskItem t = done.get(i);
            int acc = accuracy(t.duration, t.actualMinutes);
            int color = categoryColor(categoryName(t));

            TextView title = makeText(dayLabel(t.completedAt) + " - " + t.name, 15, "#1F2937", true);
            title.setPadding(0, dp(10), 0, 0);
            layoutHistory.addView(title);

            TextView info = makeText(categoryName(t) + "  ·  Est " + formatMinutes(t.duration)
                            + " / Actual " + formatMinutes(t.actualMinutes) + "  ·  " + acc + "%",
                    12, "#6B7280", false);
            info.setPadding(0, 0, 0, dp(4));
            layoutHistory.addView(info);

            layoutHistory.addView(makeBar(acc, color, dp(8)));
        }
    }

    // this is for how close the estimate was: 100% = exact, lower = further off (either way)
    private int accuracy(int est, int actual) {
        if (est <= 0 || actual <= 0) return 0;
        return Math.round(Math.min(est, actual) * 100f / Math.max(est, actual));
    }

    // this is for using "Other" when a task has no category
    private String categoryName(TaskItem t) {
        return (t.category == null || t.category.isEmpty()) ? "Other" : t.category;
    }

    // this is for giving each category its own color
    private int categoryColor(String category) {
        switch (category) {
            case "Academic": return Color.parseColor("#2E9E6B");
            case "Personal": return Color.parseColor("#3B82F6");
            case "Org":      return Color.parseColor("#8B5CF6");
            default:         return Color.parseColor("#F59E0B");
        }
    }

    // this is for making a lighter version of a color (used for the "estimated" bar)
    private int lighten(int color) {
        return Color.argb(90, Color.red(color), Color.green(color), Color.blue(color));
    }

    // this is for turning minutes into text like 45m or 1h 30m
    private String formatMinutes(int mins) {
        if (mins < 60) return mins + "m";
        int h = mins / 60, m = mins % 60;
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    // this is for "Today", "Yesterday", or a date like "Nov 28"
    private String dayLabel(long millis) {
        if (millis == 0) return "Earlier";
        long today = startOfDay(System.currentTimeMillis()).getTimeInMillis();
        long that = startOfDay(millis).getTimeInMillis();
        long daysAgo = (today - that) / (24L * 60 * 60 * 1000);
        if (daysAgo == 0) return "Today";
        if (daysAgo == 1) return "Yesterday";
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(millis));
    }

    // this is for getting 12:00 AM of the day of a given time
    private Calendar startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    // this is for a horizontal progress bar: a gray track with a colored part filled to percent
    private LinearLayout makeBar(int percent, int color, int height) {
        percent = Math.max(0, Math.min(100, percent));

        LinearLayout track = new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, height));
        track.setBackground(rounded(Color.parseColor("#F1F5F9")));
        track.setWeightSum(100);

        View fill = new View(this);
        fill.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, percent));
        fill.setBackground(rounded(color));
        track.addView(fill);
        return track;
    }

    // this is for a rounded colored background
    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(8));
        return d;
    }

    // this is for making a TextView in code
    private TextView makeText(String text, int sp, String color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(Color.parseColor(color));
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    // this is for turning dp into pixels for this screen
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}