package com.strikecannon.module;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String name, description;
    public boolean enabled, open;
    public final List<Setting> settings = new ArrayList<>();
    public Module(String name, String description) { this.name = name; this.description = description; }
}
