// Main.java

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;
import javax.swing.*;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

public class Main {

    private static final String SERVER_URL = "http://127.0.0.1:5000/detect";
    public static primframe frame;
    private static boolean openCvLoaded;

    public static VideoCapture camera = null;
    public static ScheduledExecutorService cameraExecutor = null;
    public static boolean isCameraActive = false;

    public static List<String> selectedIngredients = new ArrayList<>();

    private static boolean ensureOpenCvLoaded() {
        if (openCvLoaded) {
            return true;
        }
        try {
            nu.pattern.OpenCV.loadLocally();
            openCvLoaded = true;
            return true;
        } catch (UnsatisfiedLinkError ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    "The camera could not start because OpenCV failed to load: " + ex.getMessage(),
                    "Camera unavailable",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public static void main(String[] args) {
        if (!AppTheme.install()) {
            throw new IllegalStateException("Could not initialize the FlatLaf light theme.");
        }
        SwingUtilities.invokeLater(() -> {
            frame = new primframe();
            frame.setVisible(true);
        });
    }

    public static void enableImagePlaceholder() {
        frame.jLabel1.setIcon(null);
        frame.jLabel1.setText("<html><div style='text-align:center;color:#DCE8DF;font-size:16px'>Drop an ingredient photo here<br><span style='font-size:13px;color:#B6C7BB'>or click to browse your files</span></div></html>");
        frame.jTextArea1.setText("");
        frame.jPanel1.removeAll();
        frame.jPanel1.revalidate();
        frame.jPanel1.repaint();

    }

    public static void disableImagePlaceholder() {
        frame.jLabel1.setText(null); // 👈 clears the placeholder text
        frame.jLabel1.setIcon(null);

    }

    public static void uploadAndDetect(File selectedFile) {

        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(frame, "No file selected or file does not exist.");
            return;
        }

        try {
            disableImagePlaceholder();
            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                            "image",
                            selectedFile.getName(),
                            RequestBody.create(selectedFile, MediaType.parse("image/jpeg"))
                    ).build();

            Request request = new Request.Builder()
                    .url(SERVER_URL)
                    .post(requestBody)
                    .build();

            Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) {
                JOptionPane.showMessageDialog(frame, "Server error: " + response.code());
                return;
            }

            String respStr = response.body().string();
            JSONObject json = new JSONObject(respStr);
            String annotatedPath = json.getString("annotated_path");
            JSONArray detections = json.getJSONArray("detections");

            List<String> detectionSummaries = new ArrayList<>();
            List<String> detectedClasses = new ArrayList<>();
            Map<String, Integer> classCounts = new LinkedHashMap<>();
            Map<String, Double> confidenceTotals = new LinkedHashMap<>();
            for (int i = 0; i < detections.length(); i++) {
                JSONObject det = detections.getJSONObject(i);
                String className = det.getString("class_name");
                classCounts.merge(className, 1, Integer::sum);
                confidenceTotals.merge(className, det.getDouble("confidence"), Double::sum);
            }
            for (Map.Entry<String, Integer> entry : classCounts.entrySet()) {
                String className = entry.getKey();
                int count = entry.getValue();
                double averageConfidence = confidenceTotals.get(className) / count;
                detectedClasses.add(className);
                detectionSummaries.add(String.format("%s x %d (avg. confidence %.0f%%)", className, count, averageConfidence * 100));
            }
            File annotatedFile = new File(annotatedPath);
            if (annotatedFile.exists()) {
                BufferedImage img = ImageIO.read(annotatedFile);
                int labelWidth = frame.jLabel1.getWidth();
                int labelHeight = frame.jLabel1.getHeight();
                int imgWidth = img.getWidth();
                int imgHeight = img.getHeight();

                double scale = Math.min((double) labelWidth / imgWidth, (double) labelHeight / imgHeight);
                int newWidth = (int) (imgWidth * scale);
                int newHeight = (int) (imgHeight * scale);

                Image scaledImage = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(scaledImage);
                frame.jLabel1.setIcon(icon);
                frame.jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
                frame.jLabel1.setVerticalAlignment(SwingConstants.CENTER);
            } else {
                JOptionPane.showMessageDialog(frame, "Annotated image not found.");
            }

            // ✅ CLEAR AND POPULATE jPanel1 WITH BUTTONS
            SwingUtilities.invokeLater(() -> {
                frame.jPanel1.removeAll();

                if (detections.length() == 0) {
                        JLabel empty = new JLabel("No ingredients detected. Try another photo.");
                        empty.setForeground(AppTheme.MUTED);
                        empty.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                        frame.jPanel1.add(empty);
                    } else {
                    for (int i = 0; i < detectionSummaries.size(); i++) {
                        String className = detectedClasses.get(i);
                        JButton btn = new JButton(detectionSummaries.get(i));
                        btn.setFocusPainted(false);
                        btn.setMargin(new Insets(4, 8, 4, 8));
                        btn.setFocusable(false);
                        frame.styleDetectionButton(btn);

                        // 👇 NEW: On click, add to jPanel2
                        btn.addActionListener(e -> {
                            addSelectedIngredient(frame, className);
                        });

                        frame.jPanel1.add(btn);
                    }
                }

                frame.jPanel1.revalidate();
                frame.jPanel1.repaint();
            });
            // Also update text area
            frame.jTextArea1.setText(String.join(System.lineSeparator(), detectionSummaries));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
        }
    }

    public static void addSelectedIngredient(primframe frame, String ingredient) {
        if (selectedIngredients.contains(ingredient)) {
            return;
        }
        if (selectedIngredients.isEmpty()) {
            frame.jPanel2.removeAll();
        }
        // ✅ Add to global list immediately
        selectedIngredients.add(ingredient);

        // Create the UI component
        JPanel itemPanel = new JPanel(new BorderLayout());
        int itemHeight = 32;
        itemPanel.setPreferredSize(new java.awt.Dimension(250, 42));
        itemPanel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));
        itemPanel.setMinimumSize(new java.awt.Dimension(0, itemHeight));
        itemPanel.setBackground(AppTheme.SURFACE);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));

        JLabel label = new JLabel(ingredient);
        label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        label.setForeground(AppTheme.INK);

        JButton deleteBtn = new JButton("✕");
        deleteBtn.setFocusPainted(false);
        deleteBtn.setFont(deleteBtn.getFont().deriveFont(12f));
        deleteBtn.setMargin(new Insets(4, 6, 4, 6));
        deleteBtn.setBorderPainted(false);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setForeground(AppTheme.MUTED);
        deleteBtn.setPreferredSize(new Dimension(32, 30));
        deleteBtn.addActionListener(ev -> {
            // ✅ Remove from global list
            selectedIngredients.remove(ingredient);

            // Remove from UI
            frame.jPanel2.remove(itemPanel);
            if (selectedIngredients.isEmpty()) {
                frame.showEmptySelection();
            }
            frame.updateSelectionCount();
            frame.jPanel2.revalidate();
            frame.jPanel2.repaint();
        });

        itemPanel.add(label, BorderLayout.CENTER);
        itemPanel.add(deleteBtn, BorderLayout.EAST);

        frame.jPanel2.add(itemPanel);
        frame.updateSelectionCount();
        frame.jPanel2.revalidate();
        frame.jPanel2.repaint();
    }

    public static void startCameraCapture() {
        if (!ensureOpenCvLoaded()) {
            return;
        }
        try {
            VideoCapture capture = new VideoCapture(0);
            if (!capture.isOpened()) {
                JOptionPane.showMessageDialog(frame, "Cannot access camera.");
                return;
            }

            Mat frame = new Mat();
            if (capture.read(frame) && !frame.empty()) {
                String tempPath = System.getProperty("java.io.tmpdir") + "camera_img.jpg";
                Imgcodecs.imwrite(tempPath, frame);
                capture.release();
                uploadAndDetect(new File(tempPath));
            } else {
                JOptionPane.showMessageDialog(Main.frame, "Failed to capture image.");
                capture.release();
            }

        } catch (UnsatisfiedLinkError ex) {
            JOptionPane.showMessageDialog(frame, "OpenCV camera error: " + ex.getMessage(), "Camera unavailable", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Camera error: " + ex.getMessage());
        }
    }

    public static void startLiveCamera() {
        if (isCameraActive) {
            return;
        }

        if (!ensureOpenCvLoaded()) {
            return;
        }
        enableImagePlaceholder();

        try {
            camera = new VideoCapture(0);
            if (!camera.isOpened()) {
                camera.release();
                camera = null;
                JOptionPane.showMessageDialog(frame, "Cannot open camera. Check that a camera is connected and not in use by another app.");
                return;
            }
        } catch (UnsatisfiedLinkError ex) {
            camera = null;
            JOptionPane.showMessageDialog(frame, "OpenCV camera error: " + ex.getMessage(), "Camera unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }

        isCameraActive = true;
        cameraExecutor = Executors.newSingleThreadScheduledExecutor();

        // Update preview every 500ms (2 FPS — adjust as needed)
        cameraExecutor.scheduleAtFixedRate(() -> {
            if (!isCameraActive || !camera.isOpened()) {
                return;
            }

            Mat frame = new Mat();
            if (camera.read(frame) && !frame.empty()) {
                // Convert Mat to BufferedImage for display
                ImageIcon icon = matToImageIcon(frame);
                SwingUtilities.invokeLater(() -> {
                    Main.frame.jLabel1.setIcon(icon);
                    Main.frame.jLabel1.setText(null); // clear placeholder
                });

                // Optional: auto-detect every 2 seconds
                // (or add a "Capture & Detect" button instead)
            }
        }, 0, 500, TimeUnit.MILLISECONDS);
    }

    public static ImageIcon matToImageIcon(Mat mat) {
        try {
            MatOfByte buffer = new MatOfByte();
            Imgcodecs.imencode(".jpg", mat, buffer);
            byte[] imageData = buffer.toArray();
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(imageData));

            final int W = 540, H = 300;
            BufferedImage output = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = output.createGraphics();
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, W, H);

            double scaleX = (double) W / img.getWidth();
            double scaleY = (double) H / img.getHeight();
            double scale = Math.max(scaleX, scaleY); // COVER

            int newW = (int) (img.getWidth() * scale);
            int newH = (int) (img.getHeight() * scale);

            int x = (W - newW) / 2;
            int y = (H - newH) / 2;

            g.drawImage(img, x, y, newW, newH, null);
            g.dispose();

            return new ImageIcon(output);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void captureAndDetect() {
        if (camera == null || !camera.isOpened()) {
            JOptionPane.showMessageDialog(frame, "Camera not active.");
            return;
        }

        Mat frame = new Mat();
        if (camera.read(frame) && !frame.empty()) {
            // Save to temp file
            String tempPath = System.getProperty("java.io.tmpdir") + "live_capture.jpg";
            Imgcodecs.imwrite(tempPath, frame);

            // Run detection (your existing method)
            uploadAndDetect(new File(tempPath));
        }
    }

    public static void stopCamera() {
        isCameraActive = false;
        if (cameraExecutor != null) {
            cameraExecutor.shutdownNow();
            cameraExecutor = null;
        }
        if (camera != null) {
            camera.release();
            camera = null;
        }
        // Optional: restore placeholder
        SwingUtilities.invokeLater(() -> {
            frame.jLabel1.setIcon(null);
            frame.jLabel1.setText("<html><div style='text-align:center;color:#DCE8DF;font-size:16px'>Drop an ingredient photo here<br><span style='font-size:13px;color:#B6C7BB'>or click to browse your files</span></div></html>");
        });
    }
}
