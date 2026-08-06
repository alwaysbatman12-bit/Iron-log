package com.ironlog.app;

import android.content.Intent;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "SessionTimer")
public class SessionTimerPlugin extends Plugin {

    @PluginMethod
    public void start(PluginCall call) {
        sendCommand(SessionTimerService.ACTION_START, call);
    }

    @PluginMethod
    public void resume(PluginCall call) {
        sendCommand(SessionTimerService.ACTION_RESUME, call);
    }

    @PluginMethod
    public void pause(PluginCall call) {
        sendCommand(SessionTimerService.ACTION_PAUSE, call);
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Intent intent = new Intent(getContext(), SessionTimerService.class);
        intent.setAction(SessionTimerService.ACTION_STOP);
        getContext().startService(intent);
        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }

    private void sendCommand(String action, PluginCall call) {
        Long elapsedMsBoxed = call.getLong("elapsedMs", 0L);
        long elapsedMs = elapsedMsBoxed != null ? elapsedMsBoxed : 0L;
        String label = call.getString("label", "Session");

        Intent intent = new Intent(getContext(), SessionTimerService.class);
        intent.setAction(action);
        intent.putExtra(SessionTimerService.EXTRA_ELAPSED_MS, elapsedMs);
        intent.putExtra(SessionTimerService.EXTRA_RESUMED_AT, System.currentTimeMillis());
        intent.putExtra(SessionTimerService.EXTRA_LABEL, label);
        getContext().startForegroundService(intent);

        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }
}
