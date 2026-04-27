package com.example.diplom.ui;

import com.example.diplom.service.AppService;
import com.example.diplom.service.ExportService;

public final class AppContext {
    public static final AppService APP_SERVICE = new AppService();
    public static final ExportService EXPORT_SERVICE = new ExportService();

    private AppContext() {
    }
}
