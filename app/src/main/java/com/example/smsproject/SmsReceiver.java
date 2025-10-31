package com.example.smsproject;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;
import android.util.Log;
import android.widget.Toast;

public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";

    private static final String TRIGGER_MESSAGE = "asa na ka?";
    private static final String TRIGGER_NUMBER = "1234";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "SMS received!");

        Bundle bundle = intent.getExtras();
        if (bundle == null) {
            return;
        }

        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null || pdus.length == 0) {
            return;
        }

        for (Object pdu : pdus) {
            SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);

            String sender = smsMessage.getOriginatingAddress();
            String msg = smsMessage.getMessageBody();

            Log.d(TAG, "From: " + sender);
            Log.d(TAG, "Message: " + msg);

            if (msg != null && msg.equalsIgnoreCase(TRIGGER_MESSAGE) &&
                sender != null && sender.contains(TRIGGER_NUMBER)) {

                Log.d(TAG, "Trigger conditions met! Getting location...");

                Toast.makeText(context, "Trigger SMS received! Getting location...",
                        Toast.LENGTH_SHORT).show();

                getLocationAndReply(context, sender);
            } else {
                Log.d(TAG, "Message doesn't match trigger conditions");
            }
        }
    }

    private void getLocationAndReply(Context context, String recipientNumber) {
        LocationHelper locationHelper = new LocationHelper(context);

        locationHelper.getCurrentLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationReceived(Location location) {
                if (location != null) {
                    double lat = location.getLatitude();
                    double lng = location.getLongitude();

                    String replyMsg = "My location:\nLat: " + lat + "\nLng: " + lng;

                    Log.d(TAG, "Sending reply: " + replyMsg);

                    sendSms(recipientNumber, replyMsg);

                    Toast.makeText(context, "Location sent!", Toast.LENGTH_SHORT).show();

                } else {
                    Log.e(TAG, "Failed to get location");

                    String errorMsg = "Sorry, couldn't get my location. GPS might be off.";
                    sendSms(recipientNumber, errorMsg);

                    Toast.makeText(context, "Failed to get location", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void sendSms(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();

            smsManager.sendTextMessage(
                    phoneNumber,
                    null,
                    message,
                    null,
                    null
            );

            Log.d(TAG, "SMS sent successfully to " + phoneNumber);

        } catch (Exception e) {
            Log.e(TAG, "Failed to send SMS: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
