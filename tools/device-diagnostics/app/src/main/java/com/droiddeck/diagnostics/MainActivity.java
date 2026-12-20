package com.droiddeck.diagnostics;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.view.Gravity;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.Locale;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        StringBuilder report = new StringBuilder();
        report.append("DROIDDECK DEVICE CHECK\\n");
        report.append("========================\\n\\n");
        report.append("Model: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append('\\n');
        report.append("Android: ").append(Build.VERSION.RELEASE)
              .append(" (API ").append(Build.VERSION.SDK_INT).append(")\\n");
        report.append("Supported ABIs: ").append(join(Build.SUPPORTED_ABIS)).append('\\n');
        report.append("32-bit ABIs: ").append(join(Build.SUPPORTED_32_BIT_ABIS)).append('\\n');
        report.append("64-bit ABIs: ").append(join(Build.SUPPORTED_64_BIT_ABIS)).append("\\n\\n");

        PackageManager pm = getPackageManager();
        report.append("Vulkan feature: ")
              .append(pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL) ? "YES" : "NO")
              .append('\\n');
        report.append("Vulkan version feature: ")
              .append(pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION) ? "YES" : "NO")
              .append('\\n');

        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ConfigurationInfo gl = am.getDeviceConfigurationInfo();
        report.append("OpenGL ES requirement: ")
              .append(String.format(Locale.US, "0x%08X", gl.reqGlEsVersion)).append('\\n');
        report.append("Low-RAM device flag: ").append(am.isLowRamDevice()).append('\\n');
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memory);
        report.append("RAM total: ").append(bytes(memory.totalMem)).append('\\n');
        report.append("RAM available now: ").append(bytes(memory.availMem)).append('\\n');

        StatFs storage = new StatFs(new File(getFilesDir().getAbsolutePath()).getAbsolutePath());
        report.append("Data free: ").append(bytes(storage.getAvailableBytes())).append('\\n');
        report.append("Data total: ").append(bytes(storage.getTotalBytes())).append("\\n\\n");
        report.append("This app only reports device capabilities. It does NOT install or run games.");

        TextView text = new TextView(this);
        text.setText(report.toString());
        text.setTextSize(16);
        text.setTextIsSelectable(true);
        text.setPadding(24, 24, 24, 24);
        text.setGravity(Gravity.START);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(text);
        setContentView(scroll);
    }

    private static String join(String[] values) {
        if (values == null || values.length == 0) return "(none reported)";
        StringBuilder out = new StringBuilder();
        for (String value : values) {
            if (out.length() > 0) out.append(", ");
            out.append(value);
        }
        return out.toString();
    }

    private static String bytes(long value) {
        return String.format(Locale.US, "%.2f GiB", value / (1024.0 * 1024.0 * 1024.0));
    }
}
