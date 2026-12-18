package com.mark.milestones;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** Home screen widget: the next milestone, days left, a progress bar, and the 3 after it. Updates itself just after midnight. */
public class MilestoneWidget extends AppWidgetProvider {
    static final String ACTION_MIDNIGHT = "com.mark.milestones.MIDNIGHT";
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US);
    static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    static final int[] ROWS = {R.id.row1, R.id.row2, R.id.row3};

    @Override public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) { for (int id : ids) mgr.updateAppWidget(id, build(c)); scheduleMidnight(c); }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (ACTION_MIDNIGHT.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                || Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) updateAll(c);
    }

    @Override public void onDisabled(Context c) { c.getSystemService(AlarmManager.class).cancel(midnightIntent(c)); }

    static void updateAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, MilestoneWidget.class));
        if (ids.length == 0) return;
        RemoteViews v = build(c);
        for (int id : ids) mgr.updateAppWidget(id, v);
        scheduleMidnight(c);
    }

    static RemoteViews build(Context c) {
        ZoneId zone = ZoneId.systemDefault();
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(zone);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        List<Milestones.Milestone> up = Milestones.upcoming(now, zone);
        if (up.isEmpty()) {
            v.setTextViewText(R.id.label, "Milestones");
            v.setTextViewText(R.id.days, "All done");
            v.setTextViewText(R.id.meta, "");
            return v;
        }
        Milestones.Milestone next = up.get(0);
        long left = ChronoUnit.DAYS.between(today, next.date);
        v.setTextViewText(R.id.label, next.label);
        v.setTextViewText(R.id.days, left == 0 ? "Today!" : left == 1 ? "1 day" : String.format(Locale.US, "%,d days", left));
        v.setTextViewText(R.id.meta, next.date.format(DATE) + " · " + next.note);
        LocalDate prev = Milestones.previousDate(now, zone);
        long gap = ChronoUnit.DAYS.between(prev, next.date), gone = ChronoUnit.DAYS.between(prev, today);
        v.setProgressBar(R.id.bar, 1000, gap <= 0 ? 1000 : (int) (1000 * gone / gap), false);
        v.setTextViewText(R.id.daycount, String.format(Locale.US, "Day %,d", ChronoUnit.DAYS.between(Milestones.START, today)));
        for (int r = 0; r < ROWS.length; r++) {
            if (r + 1 < up.size()) {
                Milestones.Milestone m = up.get(r + 1);
                v.setViewVisibility(ROWS[r], View.VISIBLE);
                v.setTextViewText(ROWS[r], String.format(Locale.US, "%s · %,d d · %s", m.label, ChronoUnit.DAYS.between(today, m.date), m.date.format(SHORT)));
            } else v.setViewVisibility(ROWS[r], View.GONE);
        }
        return v;
    }

    private static PendingIntent midnightIntent(Context c) {
        return PendingIntent.getBroadcast(c, 1, new Intent(c, MilestoneWidget.class).setAction(ACTION_MIDNIGHT), PendingIntent.FLAG_IMMUTABLE);
    }

    /** An inexact alarm a minute after midnight: no special permission needed. updatePeriodMillis is the backup. */
    static void scheduleMidnight(Context c) {
        ZoneId zone = ZoneId.systemDefault();
        long at = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).plusMinutes(1).toInstant().toEpochMilli();
        c.getSystemService(AlarmManager.class).set(AlarmManager.RTC, at, midnightIntent(c));
    }
}
