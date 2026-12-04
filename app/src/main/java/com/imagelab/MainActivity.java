package com.imagelab;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("SetTextI18n")
public class MainActivity extends Activity {
    private final String[] ops = {"Grayscale", "Red channel", "Green channel", "Blue channel", "Brightness & contrast", "Gamma correction", "Image negative", "Binary threshold", "Histogram equalization", "Average filter", "Gaussian filter", "Median filter", "Sobel operator", "Prewitt operator", "Laplacian operator", "Canny edge detection", "Resize image", "Rotate image"};
    private Bitmap original, output;
    private ImageView originalView, outputView;
    private Spinner spinner;
    private TextView parameterLabel, secondLabel, stats, pixelInfo, status;
    private SeekBar parameter, second;
    private EditText pixelX, pixelY;
    private HistogramView histogram;
    private volatile boolean busy = false;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + .5f);
    }

    private TextView label(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(14), dp(16), dp(14));
        l.setBackgroundColor(Color.WHITE);
        l.setElevation(dp(2));
        return l;
    }

    private void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(top);
        parent.addView(child, p);
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(245, 247, 251));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(14), dp(12), dp(14), dp(24));
        scroll.addView(page);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(17), dp(18), dp(17));
        header.setBackgroundColor(Color.rgb(21, 34, 58));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_imagelab_logo);
        header.addView(logo, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(12), 0, 0, 0);
        brand.addView(label("ImageLab", 24, Color.WHITE, true));
        add(brand, label("DIGITAL IMAGE PROCESSING STUDIO", 10, Color.rgb(190, 202, 224), true), 3);
        header.addView(brand, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        add(page, header, 0);

        LinearLayout hero = card();
        add(hero, label("Explore images, one pixel at a time.", 20, Color.rgb(24, 36, 58), true), 0);
        add(hero, label("Apply classic DIP algorithms, inspect image statistics, and compare results. Processing happens on your phone.", 13, Color.rgb(100, 114, 137), false), 8);
        add(page, hero, 12);

        LinearLayout upload = card();
        add(upload, label("01  Upload image", 17, Color.rgb(49, 77, 196), true), 0);
        add(upload, label("Choose a JPG, JPEG, or PNG image from your device.", 14, Color.rgb(80, 96, 120), false), 4);
        add(upload, button("Choose image from gallery", this::chooseImage), 8);
        add(page, upload, 12);

        LinearLayout control = card();
        add(control, label("02  Processing controls", 17, Color.rgb(49, 77, 196), true), 0);
        spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ops));
        add(control, spinner, 8);
        parameterLabel = label("Parameter", 13, Color.rgb(80, 96, 120), true);
        add(control, parameterLabel, 8);
        parameter = new SeekBar(this);
        parameter.setMax(200);
        parameter.setProgress(100);
        add(control, parameter, 0);
        secondLabel = label("Second parameter", 13, Color.rgb(80, 96, 120), true);
        add(control, secondLabel, 8);
        second = new SeekBar(this);
        second.setMax(200);
        second.setProgress(100);
        add(control, second, 0);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onNothingSelected(AdapterView<?> p) {}

            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                updateParameterUi();
            }
        });
        parameter.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { updateLabels(); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        second.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { updateLabels(); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        add(control, button("Apply processing", this::processSelected), 10);
        add(control, button("Reset to original", () -> {
            if (original != null) {
                output = original.copy(Bitmap.Config.ARGB_8888, true);
                showOutput();
            }
        }), 4);
        add(page, control, 12);

        LinearLayout compare = card();
        add(compare, label("03  Before & after", 17, Color.rgb(49, 77, 196), true), 0);
        add(compare, label("Original image", 14, Color.rgb(80, 96, 120), true), 8);
        originalView = new ImageView(this);
        originalView.setAdjustViewBounds(true);
        originalView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        originalView.setMinimumHeight(dp(150));
        originalView.setBackgroundColor(Color.rgb(248, 249, 252));
        add(compare, originalView, 4);
        add(compare, label("Processed image", 14, Color.rgb(80, 96, 120), true), 12);
        outputView = new ImageView(this);
        outputView.setAdjustViewBounds(true);
        outputView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        outputView.setMinimumHeight(dp(150));
        outputView.setBackgroundColor(Color.rgb(248, 249, 252));
        add(compare, outputView, 4);
        add(compare, button("Save processed image", this::saveImage), 8);
        add(page, compare, 12);

        LinearLayout analysis = card();
        add(analysis, label("04  Image analysis", 17, Color.rgb(49, 77, 196), true), 0);
        stats = label("Upload and process an image to see its dimensions, pixel count, mean intensity, and intensity range.", 14, Color.rgb(80, 96, 120), false);
        add(analysis, stats, 8);
        add(analysis, label("Pixel inspector (processed image)", 14, Color.rgb(80, 96, 120), true), 12);
        LinearLayout coords = new LinearLayout(this);
        coords.setGravity(Gravity.CENTER_VERTICAL);
        pixelX = new EditText(this);
        pixelX.setHint("X");
        pixelX.setInputType(2);
        pixelX.setText("0");
        pixelY = new EditText(this);
        pixelY.setHint("Y");
        pixelY.setInputType(2);
        pixelY.setText("0");
        coords.addView(pixelX, new LinearLayout.LayoutParams(0, dp(48), 1));
        coords.addView(pixelY, new LinearLayout.LayoutParams(0, dp(48), 1));
        coords.addView(button("Inspect", this::inspectPixel));
        add(analysis, coords, 4);
        pixelInfo = label("Process an image to inspect pixel values.", 13, Color.rgb(80, 96, 120), false);
        add(analysis, pixelInfo, 8);
        add(page, analysis, 12);

        LinearLayout hist = card();
        add(hist, label("05  Intensity histogram", 17, Color.rgb(49, 77, 196), true), 0);
        add(hist, label("Pixel intensity distribution (0–255).", 13, Color.rgb(100, 114, 137), false), 4);
        histogram = new HistogramView();
        add(hist, histogram, 8);
        add(page, hist, 12);

        status = label("Ready · Images are processed locally and are not uploaded.", 12, Color.rgb(110, 125, 148), false);
        add(page, status, 16);
        setContentView(scroll);
        updateParameterUi();
    }

    private void chooseImage() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/jpeg", "image/png"});
        startActivityForResult(i, 1001);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
            try {
                Bitmap bmp = decodeBitmap(uri);
                original = bmp;
                output = null;
                originalView.setImageBitmap(bmp);
                outputView.setImageDrawable(null);
                stats.setText(String.format(Locale.US, "Image loaded: %d × %d · %d pixels. Select an operation and tap Apply processing.", bmp.getWidth(), bmp.getHeight(), (long) bmp.getWidth() * bmp.getHeight()));
                pixelInfo.setText("No processed image yet.");
                status.setText(String.format(Locale.US, "Image ready · %d × %d", bmp.getWidth(), bmp.getHeight()));
            } catch (Exception e) {
                toast("Could not open this image. Please choose a valid JPG or PNG.");
            }
        }
    }

    private Bitmap decodeBitmap(Uri uri) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new IllegalArgumentException("Invalid image");
        int sample = 1;
        while ((long) (bounds.outWidth / sample) * (bounds.outHeight / sample) > 12000000L) sample *= 2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap b = BitmapFactory.decodeStream(in, null, options);
            if (b == null) throw new IllegalArgumentException("Decode failed");
            return b;
        }
    }

    private void setParam(String text, int max, int progress) {
        parameter.setMax(max);
        parameter.setProgress(progress);
        parameterLabel.setText(text);
    }

    private void updateParameterUi() {
        if (parameterLabel == null || spinner.getSelectedItem() == null) return;
        String op = spinner.getSelectedItem().toString();
        parameterLabel.setVisibility(View.VISIBLE);
        parameter.setVisibility(View.VISIBLE);
        secondLabel.setVisibility(View.GONE);
        second.setVisibility(View.GONE);
        if (op.equals("Brightness & contrast")) {
            parameter.setMax(200);
            parameter.setProgress(100);
            parameterLabel.setText("Brightness: 0");
            secondLabel.setVisibility(View.VISIBLE);
            second.setVisibility(View.VISIBLE);
            second.setMax(300);
            second.setProgress(100);
            secondLabel.setText("Contrast: 1.00×");
        } else if (op.equals("Gamma correction")) {
            setParam("Gamma: 1.0", 290, 90);
        } else if (op.equals("Binary threshold")) {
            setParam("Threshold: 127", 255, 127);
        } else if (op.contains("filter")) {
            setParam("Kernel size: 3", 7, 1);
        } else if (op.equals("Canny edge detection")) {
            setParam("Lower threshold: 80", 255, 80);
            secondLabel.setVisibility(View.VISIBLE);
            second.setVisibility(View.VISIBLE);
            second.setMax(255);
            second.setProgress(160);
            secondLabel.setText("Upper threshold: 160");
        } else if (op.equals("Resize image")) {
            setParam("Scale: 100%", 200, 100);
        } else if (op.equals("Rotate image")) {
            setParam("Angle: 90°", 360, 270);
        } else {
            parameterLabel.setVisibility(View.GONE);
            parameter.setVisibility(View.GONE);
        }
        updateLabels();
    }

    private void updateLabels() {
        if (spinner == null || spinner.getSelectedItem() == null) return;
        String op = spinner.getSelectedItem().toString();
        if (op.equals("Brightness & contrast")) {
            parameterLabel.setText(String.format(Locale.US, "Brightness: %d", parameter.getProgress() - 100));
            secondLabel.setText(String.format(Locale.US, "Contrast: %.2f×", second.getProgress() / 100.0));
        } else if (op.equals("Gamma correction")) {
            parameterLabel.setText(String.format(Locale.US, "Gamma: %.1f", .1 + parameter.getProgress() / 100.0));
        } else if (op.equals("Binary threshold")) {
            parameterLabel.setText(String.format(Locale.US, "Threshold: %d", parameter.getProgress()));
        } else if (op.contains("filter")) {
            parameterLabel.setText(String.format(Locale.US, "Kernel size: %d", parameter.getProgress() * 2 + 1));
        } else if (op.equals("Canny edge detection")) {
            parameterLabel.setText(String.format(Locale.US, "Lower threshold: %d", parameter.getProgress()));
            secondLabel.setText(String.format(Locale.US, "Upper threshold: %d", second.getProgress()));
        } else if (op.equals("Resize image")) {
            parameterLabel.setText(String.format(Locale.US, "Scale: %d%%", parameter.getProgress()));
        } else if (op.equals("Rotate image")) {
            parameterLabel.setText(String.format(Locale.US, "Angle: %d°", parameter.getProgress() - 180));
        }
    }

    private void processSelected() {
        if (original == null) {
            toast("Choose an image first.");
            return;
        }
        if (busy) return;
        busy = true;
        status.setText("Processing…");
        final Bitmap src = original;
        final String op = spinner.getSelectedItem().toString();
        final int p = parameter.getProgress(), p2 = second.getProgress();
        new Thread(() -> {
            try {
                Bitmap result = processBitmap(src, op, p, p2);
                runOnUiThread(() -> {
                    output = result;
                    showOutput();
                    busy = false;
                    status.setText(String.format(Locale.US, "Processing complete · %d × %d", result.getWidth(), result.getHeight()));
                });
            } catch (OutOfMemoryError e) {
                runOnUiThread(() -> {
                    busy = false;
                    toast("This image is too large for the available phone memory. Try a smaller image.");
                    status.setText("Processing stopped");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    busy = false;
                    toast("Could not process image: " + e.getMessage());
                    status.setText("Processing failed");
                });
            }
        }).start();
    }

    private Bitmap processBitmap(Bitmap src, String op, int p, int p2) {
        int w = src.getWidth(), h = src.getHeight();
        int[] input = new int[w * h];
        src.getPixels(input, 0, w, 0, 0, w, h);

        switch (op) {
            case "Resize image":
                double scale = Math.max(.1, Math.max(10, p) / 100.0);
                return Bitmap.createScaledBitmap(src, Math.max(1, (int) Math.round(w * scale)), Math.max(1, (int) Math.round(h * scale)), true);
            case "Rotate image":
                Matrix m = new Matrix();
                m.postRotate(p - 180);
                return Bitmap.createBitmap(src, 0, 0, w, h, m, true);
            case "Histogram equalization":
                return equalize(input, w, h);
            case "Average filter":
            case "Gaussian filter":
            case "Median filter":
                return filter(input, w, h, op, Math.max(1, Math.min(15, p * 2 + 1)));
            case "Sobel operator":
            case "Prewitt operator":
            case "Laplacian operator":
            case "Canny edge detection":
                return edges(input, w, h, op, p, p2);
        }

        int[] out = new int[input.length];
        double contrast = p2 / 100.0, gamma = .1 + p / 100.0;
        int brightness = p - 100;
        for (int i = 0; i < input.length; i++) {
            int c = input[i], a = Color.alpha(c), r = Color.red(c), g = Color.green(c), b = Color.blue(c);
            switch (op) {
                case "Grayscale":
                    int v = (int) Math.round(.299 * r + .587 * g + .114 * b);
                    r = v;
                    g = v;
                    b = v;
                    break;
                case "Red channel":
                    g = 0;
                    b = 0;
                    break;
                case "Green channel":
                    r = 0;
                    b = 0;
                    break;
                case "Blue channel":
                    r = 0;
                    g = 0;
                    break;
                case "Brightness & contrast":
                    r = clamp((int) Math.round(r * contrast + brightness));
                    g = clamp((int) Math.round(g * contrast + brightness));
                    b = clamp((int) Math.round(b * contrast + brightness));
                    break;
                case "Gamma correction":
                    r = clamp((int) Math.round(255 * Math.pow(r / 255.0, 1 / gamma)));
                    g = clamp((int) Math.round(255 * Math.pow(g / 255.0, 1 / gamma)));
                    b = clamp((int) Math.round(255 * Math.pow(b / 255.0, 1 / gamma)));
                    break;
                case "Image negative":
                    r = 255 - r;
                    g = 255 - g;
                    b = 255 - b;
                    break;
                case "Binary threshold":
                    int q = (.299 * r + .587 * g + .114 * b) > p ? 255 : 0;
                    r = q;
                    g = q;
                    b = q;
                    break;
            }
            out[i] = Color.argb(a, r, g, b);
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888);
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private Bitmap equalize(int[] pixels, int w, int h) {
        int[] hist = new int[256], gray = new int[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            gray[i] = (int) Math.round(.299 * Color.red(c) + .587 * Color.green(c) + .114 * Color.blue(c));
            hist[gray[i]]++;
        }
        int[] cdf = new int[256];
        int sum = 0, first = 0;
        boolean found = false;
        for (int i = 0; i < 256; i++) {
            sum += hist[i];
            cdf[i] = sum;
            if (!found && sum > 0) {
                first = sum;
                found = true;
            }
        }
        int total = pixels.length;
        int[] lut = new int[256];
        for (int i = 0; i < 256; i++) {
            lut[i] = total == first ? i : clamp((int) Math.round((cdf[i] - first) / (double) Math.max(1, total - first) * 255));
        }
        int[] out = new int[pixels.length];
        for (int i = 0; i < out.length; i++) {
            int v = lut[gray[i]];
            out[i] = Color.rgb(v, v, v);
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888);
    }

    private Bitmap filter(int[] src, int w, int h, String op, int k) {
        int radius = k / 2;
        int[] out = new int[src.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                ArrayList<Integer> rs = new ArrayList<>(), gs = new ArrayList<>(), bs = new ArrayList<>();
                ArrayList<Double> weights = new ArrayList<>();
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        int xx = Math.max(0, Math.min(w - 1, x + dx)), yy = Math.max(0, Math.min(h - 1, y + dy)), c = src[yy * w + xx];
                        rs.add(Color.red(c));
                        gs.add(Color.green(c));
                        bs.add(Color.blue(c));
                        weights.add(Math.exp(-(dx * dx + dy * dy) / 2.0));
                    }
                }
                out[y * w + x] = Color.rgb(filterChannel(rs, weights, op), filterChannel(gs, weights, op), filterChannel(bs, weights, op));
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888);
    }

    private int filterChannel(List<Integer> a, List<Double> weights, String op) {
        if (op.equals("Median filter")) {
            Collections.sort(a);
            return a.get(a.size() / 2);
        }
        double sum = 0, ws = 0;
        for (int i = 0; i < a.size(); i++) {
            double wt = op.equals("Gaussian filter") ? weights.get(i) : 1;
            sum += a.get(i) * wt;
            ws += wt;
        }
        return (int) Math.round(sum / ws);
    }

    private Bitmap edges(int[] src, int w, int h, String op, int low, int high) {
        int[] gray = new int[src.length], out = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            int c = src[i];
            gray[i] = (int) Math.round(.299 * Color.red(c) + .587 * Color.green(c) + .114 * Color.blue(c));
        }
        int[][] sx = op.equals("Prewitt operator") ? new int[][]{{-1, 0, 1}, {-1, 0, 1}, {-1, 0, 1}} : new int[][]{{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}};
        int[][] sy = op.equals("Prewitt operator") ? new int[][]{{1, 1, 1}, {0, 0, 0}, {-1, -1, -1}} : new int[][]{{1, 2, 1}, {0, 0, 0}, {-1, -2, -1}};
        double[] mags = new double[src.length];
        double maxMag = 1;
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                double gx = 0, gy = 0, lap = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int v = gray[(y + dy) * w + x + dx];
                        gx += v * sx[dy + 1][dx + 1];
                        gy += v * sy[dy + 1][dx + 1];
                        lap += v * ((dx == 0 && dy == 0) ? 8 : -1);
                    }
                }
                double m = op.equals("Laplacian operator") ? Math.abs(lap) : Math.hypot(gx, gy);
                mags[y * w + x] = m;
                maxMag = Math.max(maxMag, m);
            }
        }
        for (int i = 0; i < mags.length; i++) {
            int v = op.equals("Canny edge detection") ? (mags[i] >= high ? 255 : (mags[i] >= low ? 128 : 0)) : clamp((int) Math.round(mags[i] / maxMag * 255));
            out[i] = Color.rgb(v, v, v);
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888);
    }

    private void showOutput() {
        if (output == null) return;
        Bitmap bmp = output;
        outputView.setImageBitmap(bmp);
        int[] px = new int[bmp.getWidth() * bmp.getHeight()];
        bmp.getPixels(px, 0, bmp.getWidth(), 0, 0, bmp.getWidth(), bmp.getHeight());
        double sum = 0;
        int min = 255, max = 0;
        int[] hist = new int[256];
        double[] intensities = new double[px.length];
        for (int i = 0; i < px.length; i++) {
            int c = px[i], v = (int) Math.round(.299 * Color.red(c) + .587 * Color.green(c) + .114 * Color.blue(c));
            intensities[i] = v;
            sum += v;
            min = Math.min(min, v);
            max = Math.max(max, v);
            hist[v]++;
        }
        double mean = sum / px.length, variance = 0;
        for (double v : intensities) variance += (v - mean) * (v - mean);
        variance /= px.length;
        stats.setText(String.format(Locale.US, "Dimensions: %d × %d\nTotal pixels: %d\nMean intensity: %.2f\nStd. deviation: %.2f\nIntensity range: %d–%d\nChannels: RGB output", bmp.getWidth(), bmp.getHeight(), px.length, mean, Math.sqrt(variance), min, max));
        histogram.setData(hist);
        pixelInfo.setText("Enter X and Y coordinates, then tap Inspect.");
    }

    private void inspectPixel() {
        if (output == null) {
            toast("Process an image first.");
            return;
        }
        try {
            int x = Integer.parseInt(pixelX.getText().toString()), y = Integer.parseInt(pixelY.getText().toString());
            if (x < 0 || y < 0 || x >= output.getWidth() || y >= output.getHeight()) throw new Exception();
            int c = output.getPixel(x, y);
            int gray = (int) Math.round(.299 * Color.red(c) + .587 * Color.green(c) + .114 * Color.blue(c));
            pixelInfo.setText(String.format(Locale.US, "Pixel (%d, %d)\nR: %d   G: %d   B: %d\nGrayscale intensity: %d", x, y, Color.red(c), Color.green(c), Color.blue(c), gray));
        } catch (Exception e) {
            toast("Enter valid coordinates within the image dimensions.");
        }
    }

    private void saveImage() {
        if (output == null) {
            toast("Process an image first.");
            return;
        }
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "ImageLab_" + System.currentTimeMillis() + ".png");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= 29) values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ImageLab");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new Exception("Could not create image");
            try (java.io.OutputStream stream = getContentResolver().openOutputStream(uri)) {
                if (stream == null) throw new Exception("Could not open image output");
                output.compress(Bitmap.CompressFormat.PNG, 100, stream);
            }
            toast("Saved to Pictures/ImageLab");
        } catch (Exception e) {
            toast("Save failed: " + e.getMessage());
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private class HistogramView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int[] values = new int[256];

        HistogramView() {
            super(MainActivity.this);
        }

        void setData(int[] data) {
            values = data;
            invalidate();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            super.onDraw(canvas);
            float left = dp(8), right = getWidth() - dp(8), top = dp(12), bottom = getHeight() - dp(28);
            paint.setColor(Color.rgb(238, 241, 247));
            paint.setStrokeWidth(1);
            for (int i = 0; i <= 4; i++) {
                float y = top + (bottom - top) * i / 4f;
                canvas.drawLine(left, y, right, y, paint);
            }
            int max = 1;
            for (int v : values) max = Math.max(max, v);
            paint.setColor(Color.rgb(66, 99, 235));
            paint.setStrokeWidth(Math.max(1, (right - left) / 256f));
            for (int i = 0; i < 256; i++) {
                float x = left + (right - left) * i / 255f, y = bottom - (values[i] / (float) max) * (bottom - top);
                canvas.drawLine(x, bottom, x, y, paint);
            }
            paint.setColor(Color.DKGRAY);
            paint.setTextSize(dp(10));
            canvas.drawText("0", left, bottom + dp(18), paint);
            canvas.drawText("Intensity level", getWidth() / 2f - dp(35), getHeight() - dp(4), paint);
            canvas.drawText("255", right - dp(20), bottom + dp(18), paint);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(dp(190), MeasureSpec.EXACTLY));
        }
    }
}
