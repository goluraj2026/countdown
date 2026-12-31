package com.mywidget.counter;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class CounterWidget extends AppWidgetProvider {

    // Target NEET Date: 2 May 2027 (Calendar.MAY = 4)
    private static final int TARGET_YEAR = 2027;
    private static final int TARGET_MONTH = Calendar.MAY;
    private static final int TARGET_DAY = 2;

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        // 1. आज की तारीख (Local System Time)
        Calendar localNow = Calendar.getInstance();
        int curYear = localNow.get(Calendar.YEAR);
        int curMonth = localNow.get(Calendar.MONTH);
        int curDay = localNow.get(Calendar.DAY_OF_MONTH);

        // कैलेंडर कार्ड के लिए स्ट्रिंग्स
        String monthStr = new SimpleDateFormat("MMMM", Locale.ENGLISH).format(localNow.getTime()).toUpperCase();
        String dateStr = String.valueOf(curDay);
        String dayOfWeekStr = new SimpleDateFormat("EEEE", Locale.ENGLISH).format(localNow.getTime()).toUpperCase();
        String todayLabelStr = curYear + " • TODAY";

        // 2. नीट काउंटडाउन गणना (UTC Anchor)
        Calendar start = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        start.clear();
        start.set(curYear, curMonth, curDay);

        Calendar target = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        target.clear();
        target.set(TARGET_YEAR, TARGET_MONTH, TARGET_DAY);

        long dayMillis = 24L * 60L * 60L * 1000L;
        long totalDays = (target.getTimeInMillis() - start.getTimeInMillis()) / dayMillis;

        String daysText;
        String monthDaysText;
        String progressLabelText;
        String hindiDaysText;
        int progressValue;

        if (totalDays > 0) {
            daysText = String.valueOf(totalDays);
            hindiDaysText = totalDays + " दिन";

            // Months and Days गणना
            int months = (TARGET_YEAR - curYear) * 12 + (TARGET_MONTH - curMonth);
            if (TARGET_DAY < curDay) {
                months--;
            }

            Calendar anchor = (Calendar) start.clone();
            anchor.add(Calendar.MONTH, months);
            long remDays = (target.getTimeInMillis() - anchor.getTimeInMillis()) / dayMillis;

            monthDaysText = formatMonthDays(months, remDays);
            progressLabelText = totalDays + " OF 365 DAYS REMAINING";
            progressValue = (int) Math.min(totalDays, 365L);
        } else if (totalDays == 0) {
            daysText = "0";
            hindiDaysText = "0 दिन";
            monthDaysText = "Exam Today!";
            progressLabelText = "EXAM DAY!";
            progressValue = 0;
        } else {
            daysText = "0";
            hindiDaysText = "Completed";
            monthDaysText = "Target Met";
            progressLabelText = "COMPLETED";
            progressValue = 0;
        }

        // 3. RemoteViews में डेटा सेट करना
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

        // बाएं कैलेंडर कार्ड के व्यूज़
        views.setTextViewText(R.id.tv_cal_month, monthStr);
        views.setTextViewText(R.id.tv_cal_date, dateStr);
        views.setTextViewText(R.id.tv_cal_day, dayOfWeekStr);
        views.setTextViewText(R.id.tv_cal_today, todayLabelStr);

        // दाएं काउंटडाउन के व्यूज़
        views.setTextViewText(R.id.tv_days, daysText);
        views.setTextViewText(R.id.tv_month_days, monthDaysText);
        views.setTextViewText(R.id.tv_progress_label, progressLabelText);
        views.setProgressBar(R.id.pb_red, 365, progressValue, false);
        views.setTextViewText(R.id.tv_hindi_days, hindiDaysText);
        views.setTextViewText(R.id.tv_target, "🎯 TARGET: 02-05-2027 (2 MAY 2027)");

        // विजेट अपडेट करें
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    private static String formatMonthDays(int months, long days) {
        StringBuilder sb = new StringBuilder();
        if (months > 0) {
            sb.append(months).append(months == 1 ? " Month" : " Months");
        }
        if (months > 0 && days > 0) {
            sb.append(" • ");
        }
        if (days > 0) {
            sb.append(days).append(days == 1 ? " Day" : " Days");
        }
        return sb.toString();
    }
}
