/*
 * Decompiled with CFR 0.152.
 */
package com.destroy.event;

import com.destroy.event.Event;
import com.destroy.event.EventTarget;
import com.destroy.util.ClientPaths;
import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    private final Map<Class<?>, List<EventHandler>> handlers = new HashMap();
    private static int postCount = 0;

    public void register(Object listener) {
        int count = 0;
        EventBus.writeDebug("[EventBus] register() called for: " + listener.getClass().getSimpleName());
        for (Method method : listener.getClass().getDeclaredMethods()) {
            Class<?>[] params;
            if (!method.isAnnotationPresent(EventTarget.class) || (params = method.getParameterTypes()).length != 1 || !Event.class.isAssignableFrom(params[0])) continue;
            Class<?> eventType = params[0];
            method.setAccessible(true);
            this.handlers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList()).add(new EventHandler(listener, method));
            ++count;
            String msg = "[EventBus] Registered: " + listener.getClass().getSimpleName() + "." + method.getName() + " for " + eventType.getSimpleName();
            System.out.println(msg);
            EventBus.writeDebug(msg);
        }
        if (count == 0) {
            String msg = "[EventBus] WARNING: No @EventTarget methods found in " + listener.getClass().getSimpleName();
            System.out.println(msg);
            EventBus.writeDebug(msg);
        } else {
            EventBus.writeDebug("[EventBus] Registered " + count + " event handlers for " + listener.getClass().getSimpleName());
        }
    }

    public void unregister(Object listener) {
        this.handlers.values().forEach(list -> list.removeIf(handler -> handler.listener == listener));
    }

    public void post(Event event) {
        List<EventHandler> eventHandlers = this.handlers.get(event.getClass());
        if (postCount < 5 && event.getClass().getSimpleName().equals("Render2DEvent")) {
            EventBus.writeDebug("[EventBus] Posting Render2DEvent #" + ++postCount);
            EventBus.writeDebug("[EventBus] Handlers for Render2DEvent: " + (eventHandlers == null ? "null" : Integer.valueOf(eventHandlers.size())));
            if (eventHandlers != null) {
                for (EventHandler h : eventHandlers) {
                    EventBus.writeDebug("[EventBus]   - " + h.listener.getClass().getSimpleName() + "." + h.method.getName());
                }
            }
        }
        if (eventHandlers == null || eventHandlers.isEmpty()) {
            return;
        }
        for (EventHandler handler : eventHandlers) {
            try {
                handler.method.invoke(handler.listener, event);
            }
            catch (Exception e) {
                System.err.println("[Destroy] Error invoking event handler:");
                e.printStackTrace();
            }
        }
    }

    private static void writeDebug(String message) {
        try {
            String documentsPath = ClientPaths.logsDir().getAbsolutePath();
            File logsDir = new File(documentsPath);
            File debugFile = new File(logsDir, "DESTROY_DEBUG.txt");
            FileWriter fw = new FileWriter(debugFile, true);
            fw.write("[" + new SimpleDateFormat("HH:mm:ss").format(new Date()) + "] " + message + "\n");
            fw.close();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static class EventHandler {
        final Object listener;
        final Method method;

        EventHandler(Object listener, Method method) {
            this.listener = listener;
            this.method = method;
        }
    }
}

