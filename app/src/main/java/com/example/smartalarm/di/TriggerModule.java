package com.example.smartalarm.di;

import com.example.smartalarm.data.trigger.TriggerStatusProviderImpl;
import com.example.smartalarm.domain.trigger.TriggerStatusProvider;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class TriggerModule {

    @Binds
    public abstract TriggerStatusProvider bindTriggerStatusProvider(TriggerStatusProviderImpl impl);
}
