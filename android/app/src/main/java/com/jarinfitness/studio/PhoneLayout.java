package com.jarinfitness.studio;

import android.content.res.AssetManager;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class PhoneLayout {
    private PhoneLayout() {}

    static String load(AssetManager assets) {
        try {
            String script = read(assets, "phone.js");
            String css = read(assets, "phone.css");
            return "(" + script + ")(" + JSONObject.quote(css) + ");";
        } catch (IOException error) {
            Log.w("JarinPhoneLayout", "Could not load the phone layout", error);
            return null;
        }
    }

    private static String read(AssetManager assets, String file) throws IOException {
        try (InputStream input = assets.open(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
