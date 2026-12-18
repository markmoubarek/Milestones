package com.mark.milestones;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** Full screen: a live countdown to the next milestone, ticking every second, and the whole upcoming list. */
public class MainActivity extends Activity {
    static final int GROUND = Color.parseColor("#03642B"), BOX = Color.parseColor("#015122"), INK = Color.WHITE,
            SOFT = Color.parseColor("#C8DDD0"), ACCENT = Color.parseColor("#EFDD71");
    static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US);

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView label, timer, meta, totals;
    private ProgressBar bar;
    private ListView list;
    private Milestones.Milestone next;
    private LocalDate shownDay;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            ZoneId zone = ZoneId.systemDefault();
            Instant now = Instant.now();
            if (next == null || !now.isBefore(next.instant) || !LocalDate.now(zone).equals(shownDay)) refresh();
            if (next != null) {
                Duration d = Duration.between(now, next.instant);
                if (d.isNegative()) d = Duration.ZERO;
                long days = d.toDays();
                timer.setText(String.format(Locale.US, "%s%02d:%02d:%02d", days > 0 ? days + "d " : "", d.toHours() % 24, d.toMinutes() % 60, d.getSeconds() % 60));
            }
            handler.postDelayed(this, 1000 - System.currentTimeMillis() % 1000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(GROUND);
        root.setPadding(dp(20), dp(32), dp(20), dp(12));

        label = text(17, SOFT, false);
        timer = text(40, INK, true);
        meta = text(15, SOFT, false);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2E7E4F")));
        totals = text(14, SOFT, false);
        TextView head = text(15, INK, true);
        head.setText("Coming up");

        list = new ListView(this);
        list.setDivider(null);
        list.setBackgroundColor(BOX);

        root.addView(label);
        root.addView(timer);
        root.addView(meta);
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(24)));
        root.addView(totals);
        head.setPadding(0, dp(20), 0, dp(8));
        root.addView(head);
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    @Override protected void onResume() { super.onResume(); refresh(); handler.post(tick); }
    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(tick); }

    private void refresh() {
        ZoneId zone = ZoneId.systemDefault();
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(zone);
        shownDay = today;
        List<Milestones.Milestone> up = Milestones.upcoming(now, zone);
        // Skip a time-based milestone whose exact second has already passed today.
        while (!up.isEmpty() && !up.get(0).instant.isAfter(now) && !up.get(0).date.equals(today)) up.remove(0);
        next = up.isEmpty() ? null : up.get(0);
        long dayCount = ChronoUnit.DAYS.between(Milestones.START, today);
        totals.setText(String.format(Locale.US, "Day %,d  ·  %,d weeks  ·  %,d months", dayCount, dayCount / 7, ChronoUnit.MONTHS.between(Milestones.START, today)));
        if (next == null) { label.setText("Milestones"); timer.setText("All done"); meta.setText(""); bar.setProgress(1000); return; }
        boolean isToday = next.date.equals(today);
        label.setText(next.label + (isToday ? " is today!" : ""));
        meta.setText(next.date.format(LONG) + "  ·  " + next.note);
        LocalDate prev = Milestones.previousDate(now, zone);
        long gap = ChronoUnit.DAYS.between(prev, next.date), gone = ChronoUnit.DAYS.between(prev, today);
        bar.setProgress(gap <= 0 ? 1000 : (int) (1000 * gone / gap));

        List<Milestones.Milestone> rest = up.subList(1, up.size());
        list.setAdapter(new ArrayAdapter<Milestones.Milestone>(this, android.R.layout.simple_list_item_2, android.R.id.text1, rest) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                View v = super.getView(pos, convert, parent);
                Milestones.Milestone m = getItem(pos);
                long left = ChronoUnit.DAYS.between(today, m.date);
                TextView t1 = v.findViewById(android.R.id.text1), t2 = v.findViewById(android.R.id.text2);
                t1.setText(m.label + "  —  " + String.format(Locale.US, "%,d", left) + (left == 1 ? " day" : " days"));
                t1.setTextColor(INK);
                t2.setText(m.date.format(LONG) + "  ·  " + m.note);
                t2.setTextColor(SOFT);
                return v;
            }
        });
        // Let the widgets catch up too.
        MilestoneWidget.updateAll(this);
    }

    private TextView text(int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.START);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
