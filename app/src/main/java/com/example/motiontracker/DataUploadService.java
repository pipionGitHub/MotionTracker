package com.example.motiontracker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.IBinder;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class DataUploadService extends Service {

    private static final String CHANNEL_ID = "upload_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Subida de datos", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Enviando datos...")
                .setContentText("Transfiriendo lecturas al servidor")
                .setSmallIcon(R.drawable.ic_upload)
                .build();

        startForeground(1, notification);

        new Thread(() -> {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            Cursor cursor = dbHelper.getAllReadings();

            int total = cursor.getCount();
            int count = 0;

            while (cursor.moveToNext()) {
                count++;
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
            cursor.close();

            stopForeground(true);
            stopSelf();
        }).start();

        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
