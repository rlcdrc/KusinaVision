// RecipeManager.java

import javax.swing.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

import org.json.JSONArray;
import org.json.JSONObject;

public class RecipeManager {

    private static JSONArray recipes = null;

    private static Path resolveRecipeFile() {
        Path[] candidates = {
            Paths.get("filipino_recipes.json"),
            Paths.get("src", "main", "resources", "filipino_recipes.json")
        };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return candidates[0];
    }

    public static JSONArray loadRecipes() {
        if (recipes != null) {
            return recipes;
        }
        try {
            Path recipeFile = resolveRecipeFile();
            if (!Files.isRegularFile(recipeFile)) {
                JOptionPane.showMessageDialog(null, "Recipe data not found: filipino_recipes.json");
                return new JSONArray();
            }
            String content = Files.readString(recipeFile);
            recipes = new JSONArray(content);
            return recipes;
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Recipe data not found: filipino_recipes.json");
            return new JSONArray();
        }
    }

    public static List<RecipeMatch> getRankedRecipes(List<String> selected) {
        JSONArray allRecipes = loadRecipes();
        Set<String> selectedSet = new HashSet<>(selected);
        List<RecipeMatch> matches = new ArrayList<>();

        for (int i = 0; i < allRecipes.length(); i++) {
            JSONObject recipe = allRecipes.getJSONObject(i);
            JSONArray ingredients = recipe.getJSONArray("ingredients");
            int totalCount = ingredients.length();
            int available = 0;

            for (int j = 0; j < totalCount; j++) {
                String ing = ingredients.getString(j);
                if (selectedSet.contains(ing)) {
                    available++;
                }
            }

            matches.add(new RecipeMatch(recipe, (double) available / Math.max(1, totalCount), available, totalCount));
        }

        // Sort by availableCount (desc), then by totalCount (asc)
        matches.sort((a, b) -> {
            if (b.availableCount != a.availableCount) {
                return Integer.compare(b.availableCount, a.availableCount);
            }
            return Integer.compare(a.totalCount, b.totalCount);
        });

        return matches;
    }

    public static Color getStatusColor(double ratio) {
        if (ratio >= 1.0) {
            return AppTheme.SUCCESS;
        }
        if (ratio >= 0.5) {
            return AppTheme.WARNING;
        }
        return AppTheme.DANGER;
    }

    public static Color getStatusColor(int availableCount, int totalCount) {
        if (availableCount == totalCount) {
            return AppTheme.SUCCESS;
        } else if (availableCount >= 3) {
            return AppTheme.WARNING;
        } else {
            return AppTheme.DANGER;
        }
    }

    public static void renderRecipeList(JPanel listPanel, List<RecipeMatch> matches, Consumer<JSONObject> onRecipeClick) {
        listPanel.removeAll();

        if (matches.isEmpty()) {
            JLabel empty = new JLabel("No recipes found in your data file.");
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.setForeground(AppTheme.MUTED);
            listPanel.add(empty);
        } else {
            for (RecipeMatch match : matches) {
                // Create recipe item panel with GridBagLayout for full-width control
                JPanel item = new JPanel(new GridBagLayout());
                item.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
                item.setBackground(AppTheme.SURFACE);
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                        BorderFactory.createEmptyBorder(7, 4, 7, 4)
                ));

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.insets = new Insets(4, 8, 0, 8);

                // Recipe name
                JLabel name = new JLabel(match.recipe.getString("name"));
                name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
                name.setForeground(AppTheme.INK);
                item.add(name, gbc);

                // Status line
                String statusText = String.format("Available: %d/%d", match.availableCount, match.totalCount);
                JLabel status = new JLabel(statusText);
                status.setForeground(getStatusColor(match.availableCount, match.totalCount)); // Updated
                gbc.gridy = 1;
                gbc.insets = new Insets(2, 8, 4, 8);
                item.add(status, gbc);

                // Make panel fill 100% width
                gbc.gridy = 2;
                gbc.weightx = 1.0;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                item.add(new JLabel(), gbc); // invisible filler

                // Click listener
                item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                item.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        onRecipeClick.accept(match.recipe);
                    }
                });

                listPanel.add(item);
                listPanel.add(Box.createVerticalStrut(8));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    public static void renderRecipeDetail(JPanel detailPanel, JSONObject recipe) {
        detailPanel.removeAll();
        detailPanel.setLayout(new GridBagLayout());
        detailPanel.setBackground(AppTheme.SURFACE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Recipe image (200x200)
        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(200, 200));
        imageLabel.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.setText("Loading...");
        imageLabel.setFont(imageLabel.getFont().deriveFont(Font.ITALIC));
        imageLabel.setForeground(AppTheme.MUTED);

        String recipeName = recipe.getString("name");
        String imageName = recipeName.toLowerCase()
                .replace(" ", "_")
                .replace("(", "")
                .replace(")", "")
                .replace("'", "")
                .replace("-", "_")
                .replace("–", "_") + ".jpg";

        File imageFile = new File("recipe_images", imageName);
        if (imageFile.exists()) {
            try {
                BufferedImage img = ImageIO.read(imageFile);
                Image scaledImage = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
                imageLabel.setText(null);
            } catch (IOException e) {
                imageLabel.setText("Image Error");
                imageLabel.setForeground(Color.RED);
            }
        } else {
            imageLabel.setText("No Image");
            imageLabel.setForeground(AppTheme.MUTED);
        }
        detailPanel.add(imageLabel, gbc);

        // Recipe name
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(12, 12, 8, 12);
        JLabel nameLabel = new JLabel(recipeName);
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 16f));
        nameLabel.setForeground(AppTheme.INK);
        detailPanel.add(nameLabel, gbc);

        // Ingredients header
        gbc.gridy++;
        gbc.insets = new Insets(8, 12, 6, 12);
        JLabel ingHeader = new JLabel("Ingredients:");
        ingHeader.setFont(ingHeader.getFont().deriveFont(Font.BOLD, 13f));
        ingHeader.setForeground(AppTheme.INK);
        detailPanel.add(ingHeader, gbc);

        // Compact ingredient list
        Set<String> selectedSet = new HashSet<>(Main.selectedIngredients);
        JSONArray ingredients = recipe.getJSONArray("ingredients");
        List<String> missing = new ArrayList<>();

        for (int i = 0; i < ingredients.length(); i++) {
            String ing = ingredients.getString(i);
            gbc.gridy++;
            gbc.insets = new Insets(1, 12, 1, 12);

            JLabel ingLabel = new JLabel((selectedSet.contains(ing) ? "✓ " : "– ") + ing);
            ingLabel.setFont(ingLabel.getFont().deriveFont(12f));
            ingLabel.setForeground(selectedSet.contains(ing) ? AppTheme.SUCCESS : AppTheme.MUTED);
            detailPanel.add(ingLabel, gbc);
            if (!selectedSet.contains(ing)) {
                missing.add(ing);
            }
        }

        // === STATUS SUMMARY (YOUR EXACT RULE) ===
        int totalCount = ingredients.length();
        int availableCount = totalCount - missing.size();

        gbc.gridy++;
        gbc.insets = new Insets(6, 12, 8, 12);

        JLabel statusLabel;
        Color statusColor;

        if (availableCount == totalCount) {
            // Complete: 7/7 → green
            statusLabel = new JLabel("✓ All ingredients available!");
            statusColor = new Color(0x2E7D32); // green
        } else if (availableCount >= 3) {
            // 3+ available but incomplete: 3/7 to 6/7 → orange
            statusLabel = new JLabel(String.format("Available: %d/%d ingredients", availableCount, totalCount));
            statusColor = new Color(0xEF6C00); // orange
        } else {
            // 1-2 available: 1/7, 2/7 → red
            statusLabel = new JLabel(String.format("Available: %d/%d ingredients", availableCount, totalCount));
            statusColor = new Color(0xC62828); // red
        }

        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 12f));
        statusLabel.setForeground(statusColor);
        detailPanel.add(statusLabel, gbc);
        // =======================================

        // Instructions header
        gbc.gridy++;
        gbc.insets = new Insets(16, 12, 6, 12);
        JLabel instrHeader = new JLabel("Instructions:");
        instrHeader.setFont(instrHeader.getFont().deriveFont(Font.BOLD, 13f));
        instrHeader.setForeground(AppTheme.INK);
        detailPanel.add(instrHeader, gbc);

        // Instructions text (scrollable)
        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(4, 12, 12, 12);

        JTextArea instrText = new JTextArea(recipe.getString("instructions"));
        instrText.setLineWrap(true);
        instrText.setWrapStyleWord(true);
        instrText.setEditable(false);
        instrText.setOpaque(false);
        instrText.setFont(instrText.getFont().deriveFont(12f));
        instrText.setForeground(AppTheme.INK);

        JScrollPane scrollPane = new JScrollPane(instrText);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailPanel.add(scrollPane, gbc);

        detailPanel.revalidate();
        detailPanel.repaint();
    }
}
