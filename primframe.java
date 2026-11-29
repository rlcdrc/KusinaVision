
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
/**
 *
 * @author Pololoers
 */
public class primframe extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(primframe.class.getName());
    private JSplitPane workspaceSplit;

    /**
     * Creates new form primframe
     */
    public primframe() {
        initComponents();
        buildModernLayout();
        setLocationRelativeTo(null);

        DragDrop.enableDragDrop(jLabel1);
    }

    private void configureContentPanels() {
        jTextArea1.setFont(jTextArea1.getFont().deriveFont(12f));
        jTextArea1.setForeground(AppTheme.MUTED);
        jTextArea1.setBackground(AppTheme.SURFACE);
        jTextArea1.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        jScrollPane2.setMinimumSize(new Dimension(0, 100));
        jScrollPane2.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        showEmptySelection();
    }

    private void buildModernLayout() {
        setTitle("KusinaVision — Ingredient scanner");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 700));
        setSize(1240, 820);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BACKGROUND);
        root.add(createHeader(), BorderLayout.NORTH);

        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setBackground(AppTheme.BACKGROUND);
        workspace.setBorder(BorderFactory.createEmptyBorder(22, 28, 26, 28));
        workspace.add(createWorkspaceSplit(), BorderLayout.CENTER);
        root.add(workspace, BorderLayout.CENTER);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(root, BorderLayout.CENTER);

        configureContentPanels();
        updateSelectionCount();
        pack();
        setSize(Math.max(getWidth(), 1180), Math.max(getHeight(), 780));
        workspaceSplit.setDividerLocation(0.69);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(AppTheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
                BorderFactory.createEmptyBorder(17, 28, 17, 28)
        ));

        JLabel mark = new JLabel("K");
        mark.setOpaque(true);
        mark.setBackground(AppTheme.LEAF);
        mark.setForeground(AppTheme.CALAMANSI);
        mark.setFont(mark.getFont().deriveFont(Font.BOLD, 21f));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setPreferredSize(new Dimension(42, 42));
        mark.setBorder(BorderFactory.createLineBorder(AppTheme.LEAF, 1, true));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.add(mark, BorderLayout.WEST);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("KusinaVision");
        name.setForeground(AppTheme.INK);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 19f));
        JLabel subtitle = new JLabel("Ingredient scanner");
        subtitle.setForeground(AppTheme.MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(12f));
        titles.add(name);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);
        brand.add(titles, BorderLayout.CENTER);
        header.add(brand, BorderLayout.WEST);

        JLabel context = new JLabel("From what’s in your kitchen to what’s for dinner.");
        context.setForeground(AppTheme.MUTED);
        context.setFont(context.getFont().deriveFont(13f));
        header.add(context, BorderLayout.EAST);
        return header;
    }

    private JSplitPane createWorkspaceSplit() {
        JPanel scanner = new JPanel(new BorderLayout(0, 14));
        scanner.setBackground(AppTheme.BACKGROUND);
        scanner.add(createScannerHeading(), BorderLayout.NORTH);
        scanner.add(createImageStage(), BorderLayout.CENTER);
        scanner.add(createDetectionArea(), BorderLayout.SOUTH);

        JPanel sidebar = createIngredientSidebar();
        workspaceSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scanner, sidebar);
        workspaceSplit.setResizeWeight(0.69);
        workspaceSplit.setContinuousLayout(true);
        workspaceSplit.setOneTouchExpandable(false);
        workspaceSplit.setDividerSize(18);
        workspaceSplit.setBorder(null);
        workspaceSplit.setBackground(AppTheme.BACKGROUND);
        return workspaceSplit;
    }

    private JPanel createScannerHeading() {
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("What’s on your counter?");
        title.setForeground(AppTheme.INK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Add a photo and let KusinaVision find the ingredients.");
        subtitle.setForeground(AppTheme.MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(13f));
        copy.add(title);
        copy.add(Box.createVerticalStrut(5));
        copy.add(subtitle);
        heading.add(copy, BorderLayout.CENTER);
        return heading;
    }

    private JPanel createImageStage() {
        JPanel stage = new JPanel(new BorderLayout());
        stage.setBackground(AppTheme.LEAF);
        stage.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD4DDD5), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        jLabel1.setOpaque(true);
        jLabel1.setBackground(AppTheme.LEAF);
        jLabel1.setForeground(new Color(0xDCE8DF));
        jLabel1.setFont(jLabel1.getFont().deriveFont(15f));
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setVerticalAlignment(SwingConstants.CENTER);
        jLabel1.setPreferredSize(new Dimension(680, 390));
        jLabel1.setToolTipText("Drop an image here or click to choose a file");
        stage.add(jLabel1, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBar.setOpaque(false);
        styleButton(jButton1, false);
        styleButton(jButton4, true);
        styleButton(jButton3, false);
        jButton1.setText("Start camera");
        jButton4.setText("Capture & detect");
        jButton3.setText("Clear image");
        jButton4.setEnabled(false);
        actionBar.add(jButton1);
        actionBar.add(jButton4);
        actionBar.add(jButton3);
        stage.setBorder(BorderFactory.createEmptyBorder());

        JPanel withSpacing = new JPanel(new BorderLayout(0, 12));
        withSpacing.setOpaque(false);
        withSpacing.add(stage, BorderLayout.CENTER);
        withSpacing.add(actionBar, BorderLayout.SOUTH);
        return withSpacing;
    }

    private JPanel createDetectionArea() {
        JPanel area = createSurfacePanel(new BorderLayout(0, 8));
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                BorderFactory.createEmptyBorder(14, 16, 12, 16)
        ));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Detected ingredients");
        title.setForeground(AppTheme.INK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        jLabel3.setText("Select an ingredient to add it to your list");
        jLabel3.setHorizontalAlignment(SwingConstants.RIGHT);
        jLabel3.setForeground(AppTheme.MUTED);
        jLabel3.setFont(jLabel3.getFont().deriveFont(12f));
        heading.add(title, BorderLayout.WEST);
        heading.add(jLabel3, BorderLayout.EAST);
        area.add(heading, BorderLayout.NORTH);

        jPanel1.setBackground(AppTheme.SURFACE);
        jPanel1.setMinimumSize(new Dimension(0, 0));
        jPanel1.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        jPanel1.setLayout(new WrapLayout(FlowLayout.LEFT, 8, 8));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        jScrollPane2.setViewportView(jPanel1);
        jScrollPane2.setBorder(null);
        jScrollPane2.setPreferredSize(new Dimension(640, 104));
        jScrollPane2.getViewport().setBackground(AppTheme.SURFACE);
        area.add(jScrollPane2, BorderLayout.CENTER);
        return area;
    }

    private JPanel createIngredientSidebar() {
        JPanel sidebar = createSurfacePanel(new BorderLayout(0, 16));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                BorderFactory.createEmptyBorder(19, 18, 18, 18)
        ));
        sidebar.setPreferredSize(new Dimension(330, 600));

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        jLabel4.setText("Your ingredients");
        jLabel4.setForeground(AppTheme.INK);
        jLabel4.setFont(jLabel4.getFont().deriveFont(Font.BOLD, 18f));
        titleRow.add(jLabel4, BorderLayout.WEST);
        styleButton(jButton2, false);
        jButton2.setText("Clear");
        titleRow.add(jButton2, BorderLayout.EAST);
        heading.add(titleRow, BorderLayout.NORTH);

        JLabel description = new JLabel("Build your list from the detections.");
        description.setForeground(AppTheme.MUTED);
        description.setFont(description.getFont().deriveFont(12f));
        heading.add(description, BorderLayout.SOUTH);
        sidebar.add(heading, BorderLayout.NORTH);

        jPanel2.setBackground(AppTheme.SURFACE);
        jPanel2.setMinimumSize(new Dimension(0, 0));
        jPanel2.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        jPanel2.setLayout(new BoxLayout(jPanel2, BoxLayout.Y_AXIS));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jScrollPane3.setViewportView(jPanel2);
        jScrollPane3.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, AppTheme.BORDER));
        jScrollPane3.getViewport().setBackground(AppTheme.SURFACE);
        jScrollPane3.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(jScrollPane3, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 9));
        bottom.setOpaque(false);
        JLabel hint = new JLabel("Recipes are ranked by ingredients you have.");
        hint.setForeground(AppTheme.MUTED);
        hint.setFont(hint.getFont().deriveFont(11f));
        bottom.add(hint, BorderLayout.NORTH);
        styleButton(jButton5, true);
        jButton5.setText("Find recipes");
        jButton5.setPreferredSize(new Dimension(0, 46));
        bottom.add(jButton5, BorderLayout.SOUTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createSurfacePanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(AppTheme.SURFACE);
        return panel;
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setFocusPainted(true);
        button.setFocusable(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        if (primary) {
            button.putClientProperty("JButton.buttonType", "default");
            button.setBackground(AppTheme.CALAMANSI);
            button.setForeground(AppTheme.INK);
        } else {
            button.putClientProperty("JButton.buttonType", "roundRect");
            button.setBackground(AppTheme.SURFACE_MUTED);
            button.setForeground(AppTheme.INK);
        }
    }

    public void styleDetectionButton(JButton button) {
        styleButton(button, false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                BorderFactory.createEmptyBorder(7, 11, 7, 11)
        ));
    }

    public void showEmptySelection() {
        jPanel2.removeAll();
        JLabel empty = new JLabel("<html><div style='text-align:center'>Your ingredient list is empty.<br><br><span style='color:#66756D'>Select a detection to add it here.</span></div></html>");
        empty.setForeground(AppTheme.MUTED);
        empty.setAlignmentX(CENTER_ALIGNMENT);
        empty.setBorder(BorderFactory.createEmptyBorder(18, 6, 18, 6));
        jPanel2.add(empty);
        jPanel2.revalidate();
        jPanel2.repaint();
    }

    public void updateSelectionCount() {
        int count = Main.selectedIngredients.size();
        jLabel4.setText("Your ingredients  ·  " + count);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Intelligent Vision-Based Agent for Filipino Ingredient Recognition and Recipe Recommendation ");
        setResizable(false);

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("<html><font color='#888888' size='4'>Drag image here<br>or click to upload image</font></html>");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        jTextArea1.setEditable(false);
        jTextArea1.setRows(5);
        jTextArea1.setFocusable(false);
        jScrollPane1.setViewportView(jTextArea1);

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setMaximumSize(new java.awt.Dimension(540, 250000));
        jScrollPane2.setMinimumSize(new java.awt.Dimension(540, 115));
        jScrollPane2.setPreferredSize(new java.awt.Dimension(540, 115));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setMaximumSize(new java.awt.Dimension(540, 250000));
        jPanel1.setMinimumSize(new java.awt.Dimension(540, 115));
        jPanel1.setRequestFocusEnabled(false);
        jPanel1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 8));
        jScrollPane2.setViewportView(jPanel1);

        jButton2.setText("Clear");
        jButton2.setFocusable(false);
        jButton2.setPreferredSize(new java.awt.Dimension(115, 23));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jScrollPane3.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new javax.swing.BoxLayout(jPanel2, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane3.setViewportView(jPanel2);

        jButton3.setText("CLEAR IMAGE");
        jButton3.setFocusable(false);
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton1.setText("START CAMERA");
        jButton1.setFocusable(false);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton4.setText("CAPTURE & DETECT");
        jButton4.setFocusable(false);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("OPEN RECIPE SUGGESTIONS");
        jButton5.setFocusable(false);
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Click to select ingredients");

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Selected Ingredients");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton3))
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton3)
                            .addComponent(jButton1)
                            .addComponent(jButton4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 730, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        Main.selectedIngredients.clear();
        showEmptySelection();
        updateSelectionCount();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        // TODO add your handling code here:
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(Main.frame) == JFileChooser.APPROVE_OPTION) {
            Main.uploadAndDetect(chooser.getSelectedFile());
        }

    }//GEN-LAST:event_jLabel1MouseClicked

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        if (Main.isCameraActive) {
            Main.stopCamera();
            jButton1.setText("Start camera");
            jButton4.setEnabled(false);
        }
        Main.enableImagePlaceholder();
        jPanel1.removeAll();
        jPanel1.revalidate();
        jPanel1.repaint();
        Main.selectedIngredients.clear();
        showEmptySelection();
        updateSelectionCount();
        jButton4.setEnabled(false);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        if (Main.isCameraActive) {
            Main.stopCamera();
            jButton1.setText("Start camera");
            jButton4.setEnabled(false);
        } else {
            Main.startLiveCamera();
            if (Main.isCameraActive) {
                jButton1.setText("Stop camera");
                jButton4.setEnabled(true);
            }
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        Main.captureAndDetect();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        if (Main.selectedIngredients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one ingredient first.");
            return;
        }
        RecipeDialog dialog = new RecipeDialog(this, true);
        dialog.setVisible(true);

    }//GEN-LAST:event_jButton5ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        AppTheme.install();
        java.awt.EventQueue.invokeLater(() -> {
            Main.frame = new primframe();
            Main.frame.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    public javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    public javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    public javax.swing.JPanel jPanel1;
    public javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    public javax.swing.JTextArea jTextArea1;
    // End of variables declaration//GEN-END:variables
}
