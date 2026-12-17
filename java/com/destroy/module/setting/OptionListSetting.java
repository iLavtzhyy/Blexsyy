/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.module.setting;

import com.destroy.module.setting.ItemListSetting;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class OptionListSetting
extends ItemListSetting {
    private final List<String> options;

    public OptionListSetting(String name, String ... options) {
        super(name);
        this.options = Collections.unmodifiableList(Arrays.asList(options));
    }

    public List<String> getOptions() {
        return this.options;
    }

    public OptionListSetting select(String ... values) {
        for (String v : values) {
            this.set(v, true);
        }
        return this;
    }

    public OptionListSetting selectAll() {
        for (String v : this.options) {
            this.set(v, true);
        }
        return this;
    }

    public OptionListSetting selectAllExcept(String ... except) {
        List<String> skip = Arrays.asList(except);
        for (String v : this.options) {
            if (skip.contains(v)) continue;
            this.set(v, true);
        }
        return this;
    }
}

