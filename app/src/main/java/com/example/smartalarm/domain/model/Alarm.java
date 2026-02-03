package com.example.smartalarm.domain.model;

import com.example.smartalarm.domain.logic.LogicNode;

public class Alarm {
    private long id;
    private String name;
    private boolean isEnabled;
    private LogicNode rootNode; // The logic tree

    public Alarm(long id, String name, boolean isEnabled, LogicNode rootNode) {
        this.id = id;
        this.name = name;
        this.isEnabled = isEnabled;
        this.rootNode = rootNode;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public boolean isEnabled() { return isEnabled; }
    public LogicNode getRootNode() { return rootNode; }
}
