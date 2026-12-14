package com.snap888.control;

import android.view.View;

/** Adapter implemented by the game launcher; keep game-engine details outside this library. */
public interface ControlHost {
    final class PerformanceSnapshot {
        public final Float fps;
        public final String renderer, driver, cpuLoad, gpuLoad, cpuTemperature, gpuTemperature,
                batteryTemperature, batteryLevel, batteryCurrent;
        public PerformanceSnapshot(Float fps, String renderer, String driver, String cpuLoad,
                String gpuLoad, String cpuTemperature, String gpuTemperature,
                String batteryTemperature, String batteryLevel, String batteryCurrent) {
            this.fps=fps; this.renderer=renderer; this.driver=driver; this.cpuLoad=cpuLoad;
            this.gpuLoad=gpuLoad; this.cpuTemperature=cpuTemperature; this.gpuTemperature=gpuTemperature;
            this.batteryTemperature=batteryTemperature; this.batteryLevel=batteryLevel;
            this.batteryCurrent=batteryCurrent;
        }
    }
    PerformanceSnapshot getPerformanceSnapshot();
    void sendButton(String action, boolean pressed);
    void sendAnalog(String stick, float x, float y);
    void pauseGame();
    void exitGame();
    /** Optional focused text input view; may return null. */
    default View getKeyboardAnchor() { return null; }
}
