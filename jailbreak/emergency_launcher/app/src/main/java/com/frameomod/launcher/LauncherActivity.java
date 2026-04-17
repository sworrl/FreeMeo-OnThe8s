package com.frameomod.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.List;

/**
 * Emergency Launcher for jailbroken Frameo digital photo frames.
 *
 * Provides a simple grid of large buttons for common tasks:
 * system settings, file management, APK installation, app launching,
 * ADB WiFi control, and reboot options.
 *
 * Designed for 7-10" touchscreens with dark theme and large touch targets.
 */
public class LauncherActivity extends Activity {

    private static final int REQUEST_APK_PICK = 1001;
    private static final int BUTTON_HEIGHT_DP = 80;
    private static final int GRID_COLUMNS = 3;
    private static final int PADDING_DP = 12;
    private static final int TEXT_SIZE_SP = 16;

    private TextView statusText;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Keep screen on and go fullscreen
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Build the UI programmatically (no XML layout dependency)
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF1A1A2E);
        scroll.setPadding(dp(16), dp(16), dp(16), dp(16));

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(GRID_COLUMNS);
        grid.setUseDefaultMargins(true);

        // Status bar at top
        statusText = new TextView(this);
        statusText.setTextColor(0xFF00FF88);
        statusText.setTextSize(14);
        statusText.setPadding(dp(8), dp(8), dp(8), dp(16));
        GridLayout.LayoutParams statusParams = new GridLayout.LayoutParams();
        statusParams.columnSpec = GridLayout.spec(0, GRID_COLUMNS);
        statusParams.width = GridLayout.LayoutParams.MATCH_PARENT;
        grid.addView(statusText, statusParams);

        // --- Row 1: System tools ---
        addButton(grid, "Settings",          0xFFFFA500, new View.OnClickListener() {
            public void onClick(View v) { launchSettings(); }
        });
        addButton(grid, "File Manager",      0xFF4FC3F7, new View.OnClickListener() {
            public void onClick(View v) { launchFileManager(); }
        });
        addButton(grid, "Install APK",       0xFF81C784, new View.OnClickListener() {
            public void onClick(View v) { pickAndInstallApk(); }
        });

        // --- Row 2: Apps ---
        addButton(grid, "Terminal",          0xFFCE93D8, new View.OnClickListener() {
            public void onClick(View v) { launchTerminal(); }
        });
        addButton(grid, "On the 8's",       0xFF64B5F6, new View.OnClickListener() {
            public void onClick(View v) { launchApp("com.onthe8s", "com.onthe8s/.MainActivity"); }
        });
        addButton(grid, "Frameo",            0xFFFFAB91, new View.OnClickListener() {
            public void onClick(View v) { launchApp("net.frameo.frame", null); }
        });

        // --- Row 3: System control ---
        addButton(grid, "ADB WiFi",         0xFF80DEEA, new View.OnClickListener() {
            public void onClick(View v) { showAdbWifiDialog(); }
        });
        addButton(grid, "Reboot",            0xFFEF5350, new View.OnClickListener() {
            public void onClick(View v) { confirmReboot("reboot", "Reboot the device?"); }
        });
        addButton(grid, "Recovery",          0xFFFF7043, new View.OnClickListener() {
            public void onClick(View v) { confirmReboot("reboot recovery", "Reboot to recovery mode?"); }
        });

        // --- Row 4: Extra ---
        addButton(grid, "Bootloader",        0xFFFFCA28, new View.OnClickListener() {
            public void onClick(View v) { confirmReboot("reboot loader", "Reboot to Mask ROM / bootloader?"); }
        });
        addButton(grid, "App Info",          0xFF90A4AE, new View.OnClickListener() {
            public void onClick(View v) { showDeviceInfo(); }
        });
        addButton(grid, "Wallpaper",         0xFFA5D6A7, new View.OnClickListener() {
            public void onClick(View v) { launchWallpaper(); }
        });

        scroll.addView(grid);
        setContentView(scroll);

        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    // ---- UI Helpers ----

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void addButton(GridLayout grid, String label, int color, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(0xFFFFFFFF);
        btn.setTextSize(TEXT_SIZE_SP);
        btn.setAllCaps(false);
        btn.setBackgroundColor(color);
        btn.setOnClickListener(listener);
        btn.setPadding(dp(PADDING_DP), dp(PADDING_DP), dp(PADDING_DP), dp(PADDING_DP));

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = dp(BUTTON_HEIGHT_DP);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        grid.addView(btn, params);
    }

    private void updateStatus() {
        String ip = getDeviceIp();
        String adbPort = getSystemProp("service.adb.tcp.port");
        String model = getSystemProp("ro.product.model");
        String serial = getSystemProp("ro.serialno");
        boolean adbWifi = !"".equals(adbPort) && !"0".equals(adbPort) && !"-1".equals(adbPort);

        StringBuilder sb = new StringBuilder();
        sb.append("Device: ").append(model).append("  |  Serial: ").append(serial).append("\n");
        sb.append("IP: ").append(ip != null ? ip : "N/A");
        if (adbWifi) {
            sb.append("  |  ADB WiFi: ").append(ip != null ? ip : "?").append(":").append(adbPort);
            sb.append("  [ON]");
        } else {
            sb.append("  |  ADB WiFi: OFF");
        }
        statusText.setText(sb.toString());
    }

    // ---- Launchers ----

    private void launchSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (Exception e) {
            toast("Cannot open Settings: " + e.getMessage());
        }
    }

    private void launchFileManager() {
        // Try common file managers in order of preference
        String[][] fileManagers = {
            {"com.estrongs.android.pop", null},           // ES File Explorer
            {"com.ghisler.android.TotalCommander", null}, // Total Commander
            {"com.google.android.documentsui", null},     // Documents
            {"com.android.documentsui", null},             // AOSP file manager
        };

        for (String[] fm : fileManagers) {
            try {
                Intent intent;
                if (fm[1] != null) {
                    intent = new Intent();
                    intent.setComponent(new ComponentName(fm[0], fm[1]));
                } else {
                    intent = getPackageManager().getLaunchIntentForPackage(fm[0]);
                }
                if (intent != null) {
                    startActivity(intent);
                    return;
                }
            } catch (Exception ignored) {}
        }

        // Fallback: open the storage root with ACTION_VIEW
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse("file:///sdcard"), "resource/folder");
            startActivity(Intent.createChooser(intent, "Open File Manager"));
        } catch (Exception e) {
            toast("No file manager installed. Install ES File Explorer or similar.");
        }
    }

    private void pickAndInstallApk() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/vnd.android.package-archive");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Select APK"), REQUEST_APK_PICK);
        } catch (Exception e) {
            // Fallback: try to install from a known path
            toast("No file picker available. Push APK via ADB and use: adb install app.apk");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_APK_PICK && resultCode == RESULT_OK && data != null) {
            Uri apkUri = data.getData();
            if (apkUri != null) {
                Intent installIntent = new Intent(Intent.ACTION_VIEW);
                installIntent.setDataAndType(apkUri, "application/vnd.android.package-archive");
                installIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    startActivity(installIntent);
                } catch (Exception e) {
                    toast("Cannot install APK: " + e.getMessage());
                }
            }
        }
    }

    private void launchTerminal() {
        // Try common terminal emulators
        String[] terminals = {
            "jackpal.androidterm",
            "com.termux",
            "yarolegovich.materialterminal",
        };
        for (String pkg : terminals) {
            Intent intent = getPackageManager().getLaunchIntentForPackage(pkg);
            if (intent != null) {
                startActivity(intent);
                return;
            }
        }
        toast("No terminal emulator installed. Install Android Terminal Emulator or Termux.");
    }

    private void launchApp(String packageName, String componentStr) {
        try {
            Intent intent;
            if (componentStr != null) {
                String[] parts = componentStr.split("/");
                intent = new Intent(Intent.ACTION_MAIN);
                intent.setComponent(new ComponentName(parts[0], parts[1]));
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
            } else {
                intent = getPackageManager().getLaunchIntentForPackage(packageName);
            }
            if (intent != null) {
                startActivity(intent);
            } else {
                toast(packageName + " is not installed.");
            }
        } catch (Exception e) {
            toast("Cannot launch " + packageName + ": " + e.getMessage());
        }
    }

    private void launchWallpaper() {
        try {
            startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));
        } catch (Exception e) {
            toast("Cannot open wallpaper picker: " + e.getMessage());
        }
    }

    // ---- ADB WiFi ----

    private void showAdbWifiDialog() {
        String ip = getDeviceIp();
        String port = getSystemProp("service.adb.tcp.port");
        boolean isOn = !"".equals(port) && !"0".equals(port) && !"-1".equals(port);

        String message;
        if (isOn) {
            message = "ADB WiFi is currently ENABLED\n\n"
                    + "Connect from your computer:\n"
                    + "  adb connect " + (ip != null ? ip : "<device_ip>") + ":" + port + "\n\n"
                    + "Disable ADB WiFi?";
        } else {
            message = "ADB WiFi is currently DISABLED\n\n"
                    + "Device IP: " + (ip != null ? ip : "not connected to WiFi") + "\n\n"
                    + "Enable ADB WiFi on port 5555?";
        }

        final boolean currentlyOn = isOn;
        new AlertDialog.Builder(this)
            .setTitle("ADB WiFi Control")
            .setMessage(message)
            .setPositiveButton(isOn ? "Disable" : "Enable", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    toggleAdbWifi(!currentlyOn);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void toggleAdbWifi(boolean enable) {
        if (enable) {
            runRootCommand("setprop service.adb.tcp.port 5555");
            runRootCommand("stop adbd");
            runRootCommand("start adbd");
            toast("ADB WiFi enabled on port 5555");
        } else {
            runRootCommand("setprop service.adb.tcp.port -1");
            runRootCommand("stop adbd");
            runRootCommand("start adbd");
            toast("ADB WiFi disabled");
        }
        // Update status after a short delay
        handler.postDelayed(new Runnable() {
            public void run() { updateStatus(); }
        }, 1000);
    }

    // ---- Reboot ----

    private void confirmReboot(final String command, String message) {
        new AlertDialog.Builder(this)
            .setTitle("Confirm")
            .setMessage(message)
            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    runRootCommand(command);
                }
            })
            .setNegativeButton("No", null)
            .show();
    }

    // ---- Device Info ----

    private void showDeviceInfo() {
        StringBuilder sb = new StringBuilder();
        String[] props = {
            "ro.product.model",
            "ro.product.device",
            "ro.product.board",
            "ro.product.manufacturer",
            "ro.build.display.id",
            "ro.build.version.release",
            "ro.build.version.sdk",
            "ro.build.type",
            "ro.hardware",
            "ro.serialno",
            "ro.secure",
            "ro.debuggable",
            "ro.adb.secure",
            "persist.sys.usb.config",
            "service.adb.tcp.port",
            "dalvik.vm.heapsize",
            "ro.sf.lcd_density",
        };

        for (String prop : props) {
            String val = getSystemProp(prop);
            sb.append(prop).append(" = ").append(val).append("\n");
        }

        // Add memory info
        String meminfo = runShellCommand("cat /proc/meminfo | head -3");
        if (meminfo != null) {
            sb.append("\n").append(meminfo);
        }

        // Add disk info
        String df = runShellCommand("df /system /data 2>/dev/null");
        if (df != null) {
            sb.append("\n").append(df);
        }

        new AlertDialog.Builder(this)
            .setTitle("Device Information")
            .setMessage(sb.toString())
            .setPositiveButton("OK", null)
            .show();
    }

    // ---- Utility Methods ----

    private String getDeviceIp() {
        try {
            // Try WifiManager first
            WifiManager wm = (WifiManager) getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                WifiInfo wi = wm.getConnectionInfo();
                if (wi != null) {
                    int ipInt = wi.getIpAddress();
                    if (ipInt != 0) {
                        return String.format("%d.%d.%d.%d",
                            ipInt & 0xFF, (ipInt >> 8) & 0xFF,
                            (ipInt >> 16) & 0xFF, (ipInt >> 24) & 0xFF);
                    }
                }
            }
        } catch (Exception ignored) {}

        // Fallback: enumerate network interfaces
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface ni : interfaces) {
                if (ni.isLoopback() || !ni.isUp()) continue;
                List<InetAddress> addrs = Collections.list(ni.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    private String getSystemProp(String key) {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"getprop", key});
            BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = br.readLine();
            br.close();
            process.waitFor();
            return line != null ? line.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private String runShellCommand(String command) {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
            BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            br.close();
            process.waitFor();
            return sb.toString().trim();
        } catch (Exception e) {
            return null;
        }
    }

    private void runRootCommand(String command) {
        try {
            Process su = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(su.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            su.waitFor();
        } catch (Exception e) {
            toast("Root command failed: " + e.getMessage());
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
