package ir.hamed.klox;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimegooWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_WIDGET_SPEAK = "ir.hamed.klox.action.WIDGET_SPEAK";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_timegoo);
            String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
            String date = new SimpleDateFormat("yyyy/MM/dd", Locale.US).format(new Date());
            views.setTextViewText(R.id.widgetClock, persian(time));
            views.setTextViewText(R.id.widgetDate, "تاریخ: " + persian(date));

            Intent speak = new Intent(context, TimegooWidgetProvider.class);
            speak.setAction(ACTION_WIDGET_SPEAK);
            speak.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            PendingIntent pi = PendingIntent.getBroadcast(context, 7100 + id, speak,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widgetRoot, pi);
            manager.updateAppWidget(id, views);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_WIDGET_SPEAK.equals(intent.getAction())) {
            Intent service = new Intent(context, ClockAnnouncementService.class);
            service.setAction(ACTION_WIDGET_SPEAK);
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(service);
            } else {
                context.startService(service);
            }
        }
    }

    private static String persian(String s) {
        return s.replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳')
                .replace('4','۴').replace('5','۵').replace('6','۶').replace('7','۷')
                .replace('8','۸').replace('9','۹');
    }
}
