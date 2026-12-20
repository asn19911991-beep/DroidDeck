package com.droiddeck.diagnostics;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.view.Gravity;
import android.widget.ScrollView;
import android.widget.TextView;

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
        report.append("Vulkan feature declared: ")
              .append(pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL) ? "YES" : "NO")
              .append('\\n');
        report.append("Vulkan version feature declared: ")
              .append(pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION) ? "YES" : "NO")
              .append('\\n');

        report.append("\\nOpenGL runtime probe (EGL):\\n");
        report.append(probeOpenGl());

        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ConfigurationInfo gl = am.getDeviceConfigurationInfo();
        report.append("\\nOpenGL ES requirement: ")
              .append(String.format(Locale.US, "0x%08X", gl.reqGlEsVersion)).append('\\n');
        report.append("Low-RAM device flag: ").append(am.isLowRamDevice()).append('\\n');
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memory);
        report.append("RAM total: ").append(bytes(memory.totalMem)).append('\\n');
        report.append("RAM available now: ").append(bytes(memory.availMem)).append('\\n');

        StatFs storage = new StatFs(getFilesDir().getAbsolutePath());
        report.append("Data free: ").append(bytes(storage.getAvailableBytes())).append('\\n');
        report.append("Data total: ").append(bytes(storage.getTotalBytes())).append("\\n\\n");
        report.append("Vulkan YES above is an Android feature declaration, not a Vulkan conformance test.\\n");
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

    private static String probeOpenGl() {
        EGLDisplay display = EGL14.EGL_NO_DISPLAY;
        EGLContext context = EGL14.EGL_NO_CONTEXT;
        EGLSurface surface = EGL14.EGL_NO_SURFACE;
        boolean initialized = false;
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            if (display == EGL14.EGL_NO_DISPLAY) return "EGL display: unavailable (0x"
                    + Integer.toHexString(EGL14.eglGetError()) + ")\\n";
            int[] versions = new int[2];
            initialized = EGL14.eglInitialize(display, versions, 0, versions, 1);
            if (!initialized) return "EGL initialize: failed (0x"
                    + Integer.toHexString(EGL14.eglGetError()) + ")\\n";

            int[] configAttrs = {
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] count = new int[1];
            if (!EGL14.eglChooseConfig(display, configAttrs, 0, configs, 0, 1, count, 0)
                    || count[0] == 0) {
                return "EGL config: unavailable (0x" + Integer.toHexString(EGL14.eglGetError()) + ")\\n";
            }

            int[] surfaceAttrs = {EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE};
            surface = EGL14.eglCreatePbufferSurface(display, configs[0], surfaceAttrs, 0);
            int[] contextAttrs = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
            context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, contextAttrs, 0);
            if (surface == EGL14.EGL_NO_SURFACE || context == EGL14.EGL_NO_CONTEXT) {
                return "EGL context/surface: unavailable (0x"
                        + Integer.toHexString(EGL14.eglGetError()) + ")\\n";
            }
            if (!EGL14.eglMakeCurrent(display, surface, surface, context)) {
                return "EGL make-current: failed (0x"
                        + Integer.toHexString(EGL14.eglGetError()) + ")\\n";
            }

            StringBuilder out = new StringBuilder();
            out.append("EGL version: ").append(EGL14.eglQueryString(display, EGL14.EGL_VERSION)).append('\\n');
            out.append("GL vendor: ").append(glString(GLES20.GL_VENDOR)).append('\\n');
            out.append("GL renderer: ").append(glString(GLES20.GL_RENDERER)).append('\\n');
            out.append("GL version: ").append(glString(GLES20.GL_VERSION)).append('\\n');
            out.append("GL extensions: ").append(glString(GLES20.GL_EXTENSIONS)).append('\\n');
            return out.toString();
        } catch (RuntimeException e) {
            return "OpenGL probe error: " + e.getClass().getSimpleName() + ": " + e.getMessage() + "\\n";
        } finally {
            if (display != EGL14.EGL_NO_DISPLAY && initialized) {
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE,
                        EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface);
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context);
                EGL14.eglTerminate(display);
            }
        }
    }

    private static String glString(int name) {
        String value = GLES20.glGetString(name);
        return value == null ? "(unavailable)" : value;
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
