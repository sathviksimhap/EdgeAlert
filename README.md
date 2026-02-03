Edge Alert Alarm App

Edge Alert Alarm App is an Android application that allows users to create alarms based on time, location, weather, or other custom conditions instead of only fixed clock times.
Users define what should trigger an alarm, and the app continuously evaluates those conditions and fires the alarm when they are met.


Features:

    Time-based alarms
    
    Location-based alarms (entering or leaving a place)
    
    Weather-based alarms (rain, temperature thresholds, etc.)
    
    One-time and repeating alarms
    
    Custom alarm tones and vibration settings
    
    Works offline using cached data
    

Example Use Cases:

    Wake me at 7 AM
    
    Alert me when I arrive at college
    
    Notify me if it will rain today
    
    Remind me when temperature drops below 15°C
    
    Trigger alarm when I leave home
    

How It Works:

    User creates an alarm with a trigger condition
    
    App stores the alarm rule locally
    
    Background workers periodically check conditions
    
    When a condition evaluates to true, the alarm fires
    
    Trigger sources include:
    
        System time
        
        Device location
        
        Weather data from an open weather API
        

Permissions Used:

    Location (for location-based alarms)
    
    Internet (for weather updates)
    
    Notifications
    
    Exact alarms or foreground service (depending on Android version)
    
    Permissions are requested only when required for enabled features.
    

Tech Stack:

    Language: Java
    
    IDE: Android Studio
    
    Architecture Pattern: MVVM
    
    Local Database: Room
    
    Background Processing: WorkManager and AlarmManager
    

Future Improvements:

    Combine multiple conditions using AND / OR logic
    
    Smart alarm suggestions based on usage patterns
    
    Cloud backup and sync
    
    Home screen widgets
    
    Voice-based alarm creation
    
