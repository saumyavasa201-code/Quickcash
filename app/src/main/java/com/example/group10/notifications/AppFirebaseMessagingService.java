package com.example.group10.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.util.Log;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.group10.ui.JobDetailActivity;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class AppFirebaseMessagingService extends FirebaseMessagingService {

    protected double distanceInKm(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM Token", "Token: " + token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        Log.d("FCM", "Message received: " + message.getData().toString());

        final Map<String, String> data = message.getData();

        if (data.isEmpty()) {
            Log.w("FCM", "No data payload found.");
            return;
        }

        final String jobId = data.get("job_id");
        final String jobTitle = data.get("job_title");
        final String jobLatStr = data.get("job_latitude");
        final String jobLonStr = data.get("job_longitude");

        if (jobId == null || jobLatStr == null || jobLonStr == null) return;

        double jobLat, jobLon;
        try {
            jobLat = Double.parseDouble(jobLatStr);
            jobLon = Double.parseDouble(jobLonStr);
        } catch (NumberFormatException e) {
            Log.w("FCM", "Invalid latitude or longitude format.");
            return;
        }

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String userRole = prefs.getString("user_role", "");
        String userEmail = prefs.getString("user_email", "");

        Log.d("FCM", "User role is: " + userRole);

        if (!userRole.equalsIgnoreCase("EMPLOYEE")) {
            Log.d("FCM", "User is not an employee. Skipping notification.");
            return;
        }

        String notificationTitle = "New Job Posted";
        String notificationText = "A new job has been posted in your area";

        if (message.getNotification() != null) {
            RemoteMessage.Notification notification = message.getNotification();
            if (notification.getTitle() != null) {
                notificationTitle = notification.getTitle();
            }
            if (notification.getBody() != null) {
                notificationText = notification.getBody();
            }
        }

        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            Log.d("FCM", "LocationManager is null.");
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d("FCM", "Location permission not granted.");
            return;
        }

        Location userLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (userLocation == null) {
            userLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            Log.d("FCM", "User location is null.");
        } else {
            Log.d("FCM", "User location: " + userLocation.getLatitude() + ", " + userLocation.getLongitude());
        }

        if (userLocation != null) {
            double userLat = userLocation.getLatitude();
            double userLon = userLocation.getLongitude();

            double distance = distanceInKm(userLat, userLon, jobLat, jobLon);
            Log.d("FCM", "Distance to job: " + distance + " km");

            if (distance <= 30) {
                showNotification(jobId, userEmail, jobTitle, notificationTitle, notificationText);
            } else {
                Log.d("FCM", "Job is farther than 30km. Skipping notification.");
            }
        }
    }

    private void showNotification(String jobId, String userEmail, String jobTitle, String title, String text) {
        Intent intent = new Intent(this, JobDetailActivity.class);
        intent.putExtra("JOB_ID", jobId);
        intent.putExtra("USER_EMAIL_KEY", userEmail);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                getApplicationContext(),
                10,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );

        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (notificationManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "jobs_channel",
                    "Job Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications about new job postings within 30km");
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, "jobs_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text + " - " + jobTitle.trim())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        int id = (int) System.currentTimeMillis();
        notificationManager.notify(id, notificationBuilder.build());
    }
}
