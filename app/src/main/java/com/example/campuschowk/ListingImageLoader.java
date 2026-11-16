package com.example.campuschowk;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class ListingImageLoader {
    private static final int MAX_DOWNLOAD_BYTES = 6 * 1024 * 1024;

    private ListingImageLoader() {}

    public static void load(ImageView image, TextView status, String imageUrl) {
        final int targetWidth = Math.max(480, image.getWidth());
        final int targetHeight = Math.max(320, image.getHeight());
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(imageUrl);
                if (!"https".equalsIgnoreCase(url.getProtocol())) {
                    throw new IllegalArgumentException("Listing image URL must use HTTPS.");
                }
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(7000);
                connection.setRequestMethod("GET");
                int response = connection.getResponseCode();
                if (response < 200 || response >= 300) throw new IllegalStateException("Image request failed.");
                int declaredSize = connection.getContentLength();
                if (declaredSize > MAX_DOWNLOAD_BYTES) throw new IllegalStateException("Image is too large.");

                byte[] bytes;
                try (InputStream input = connection.getInputStream();
                     ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    byte[] chunk = new byte[8192];
                    int total = 0;
                    int read;
                    while ((read = input.read(chunk)) != -1) {
                        total += read;
                        if (total > MAX_DOWNLOAD_BYTES) throw new IllegalStateException("Image is too large.");
                        output.write(chunk, 0, read);
                    }
                    bytes = output.toByteArray();
                }

                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetWidth, targetHeight);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
                if (bitmap == null) throw new IllegalStateException("Unsupported image.");
                main.post(() -> {
                    if (image.getWindowToken() == null) {
                        bitmap.recycle();
                        return;
                    }
                    image.setImageBitmap(bitmap);
                    status.setVisibility(View.GONE);
                });
            } catch (Exception error) {
                main.post(() -> {
                    if (image.getWindowToken() != null) {
                        status.setText("Photo unavailable");
                        status.setVisibility(View.VISIBLE);
                    }
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        }, "listing-image-loader").start();
    }

    private static int sampleSize(int width, int height, int targetWidth, int targetHeight) {
        int sample = 1;
        if (width <= 0 || height <= 0) return sample;
        while (width / (sample * 2) >= targetWidth && height / (sample * 2) >= targetHeight) {
            sample *= 2;
        }
        return sample;
    }
}
