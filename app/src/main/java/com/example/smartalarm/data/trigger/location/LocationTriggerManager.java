package com.example.smartalarm.data.trigger.location;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.example.smartalarm.receiver.GeofenceReceiver;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import dagger.hilt.android.qualifiers.ApplicationContext;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class LocationTriggerManager {

    private final GeofencingClient geofencingClient;
    private final Context context;

    @Inject
    public LocationTriggerManager(@ApplicationContext Context context) {
        this.context = context;
        this.geofencingClient = LocationServices.getGeofencingClient(context);
    }

    @SuppressLint("MissingPermission") // Permissions checked in UI
    public void addGeofence(String triggerId, double lat, double lon, float radius, long expirationDuration) {
        Geofence geofence = new Geofence.Builder()
                .setRequestId(triggerId)
                .setCircularRegion(lat, lon, radius)
                .setExpirationDuration(expirationDuration) // Geofence.NEVER_EXPIRE
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT)
                .build();

        GeofencingRequest request = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build();

        geofencingClient.addGeofences(request, getGeofencePendingIntent(triggerId));
    }

    public void removeGeofence(String triggerId) {
        geofencingClient.removeGeofences(java.util.Collections.singletonList(triggerId));
    }

    private PendingIntent getGeofencePendingIntent(String triggerId) {
        Intent intent = new Intent(context, GeofenceReceiver.class);
        intent.setAction("ACTION_GEOFENCE_EVENT");
        // We might want a generic pending intent to handle all geofences?
        // Actually, GeofencingEvent tells us the RequestID(s) that triggered.
        // So we can use a single PendingIntent for ALL geofences.
        // But the previous implementation (TimeTrigger) used distinct pending intents.
        // For Geofence, it is efficient to use one.
        
        return PendingIntent.getBroadcast(
                context, 
                0, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
