package com.jarinfitness.studio;

import android.content.res.AssetManager;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Phone layout fixes for the JARIN pages: assets/phone.js is called with assets/phone.css after each page loads. */
final class PhoneLayout {
    private PhoneLayout() { }

    /** The script to run in the page, or null if the assets cannot be read. */
    static String load(AssetManager assets) {
        try {
            return "(" + read(assets, "phone.js") + ")(" + JSONObject.quote(read(assets, "phone.css")) + ");";
        } catch (IOException error) {
            Log.w("JarinPhoneLayout", "Could not load the phone layout", error);
            return null;
        }
    }

    private static String read(AssetManager assets, String name) throws IOException {
        try (InputStream in = assets.open(name); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) != -1; ) out.write(buffer, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
