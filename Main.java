// Ніколайчук Артур
// Практика дослідницька
// Програма "Cтворення схем української вишивки засобами Java"

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main extends JFrame {
    private final int rows = 31;
    private final int cols = 31;
    private final int cellSize = 20;

    private Color[][] grid = new Color[rows][cols];

    private Color selectedColor = Color.BLACK;

    private boolean verticalSymmetry = true;
    private boolean horizontalSymmetry = true;

    private DrawPanel drawPanel;

    public Main() {

        setTitle("Схеми української вишивки");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, rows * cellSize + 150);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        drawPanel = new DrawPanel();
        drawPanel.setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.add(drawPanel);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton blackBtn = new JButton("Чорний");
        JButton whiteBtn = new JButton("Білий");
        JButton otherColorBtn = new JButton("Інший колір...");
        JButton clearBtn = new JButton("Очистити");
        JButton openBtn = new JButton("Відкрити PNG");
        JButton saveBtn = new JButton("Зберегти PNG");

        JCheckBox verticalBox = new JCheckBox("Вертикальна", true);
        JCheckBox horizontalBox = new JCheckBox("Горизонтальна", true);

        JButton generateBtn = new JButton("Згенерувати Артур");

        blackBtn.addActionListener(e -> selectedColor = Color.BLACK);
        whiteBtn.addActionListener(e -> selectedColor = Color.WHITE);

        otherColorBtn.addActionListener(e -> {
            Color color = JColorChooser.showDialog(this, "Оберіть колір", selectedColor);
            if (color != null) {
                selectedColor = color;
            }
        });

        verticalBox.addActionListener(e ->
                verticalSymmetry = verticalBox.isSelected());

        horizontalBox.addActionListener(e ->
                horizontalSymmetry = horizontalBox.isSelected());

        clearBtn.addActionListener(e -> {
            clearGrid();
            drawPanel.repaint();
        });

        openBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (loadImage(file)) {
                    JOptionPane.showMessageDialog(this, "Схему успішно завантажено!");
                }
            }
        });

        saveBtn.addActionListener(e -> saveImage());

        generateBtn.addActionListener(e -> {
            clearGrid();
            generatePattern();
            drawPanel.repaint();
        });

        controlPanel.add(blackBtn);
        controlPanel.add(whiteBtn);
        controlPanel.add(otherColorBtn);
        controlPanel.add(verticalBox);
        controlPanel.add(horizontalBox);
        controlPanel.add(generateBtn);
        controlPanel.add(openBtn);
        controlPanel.add(saveBtn);
        controlPanel.add(clearBtn);

        add(centerWrapper, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        generatePattern();
        setVisible(true);
    }

    private void clearGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = null;
            }
        }
    }

    private void paintCell(int row, int col, Color color) {

        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return;
        }

        grid[row][col] = color;

        if (verticalSymmetry) {
            int mirrorCol = cols - 1 - col;
            grid[row][mirrorCol] = color;
        }

        if (horizontalSymmetry) {
            int mirrorRow = rows - 1 - row;
            grid[mirrorRow][col] = color;
        }

        if (verticalSymmetry && horizontalSymmetry) {
            int mirrorCol = cols - 1 - col;
            int mirrorRow = rows - 1 - row;

            grid[mirrorRow][mirrorCol] = color;
        }
    }

    private boolean loadImage(File file) {
        try {
            BufferedImage image = ImageIO.read(file);

            if (image == null) {
                JOptionPane.showMessageDialog(this, "Не вдалося розпізнати зображення: " + file.getName());
                return false;
            }

            int expectedWidth = cols * cellSize;
            int expectedHeight = rows * cellSize;

            if (image.getWidth() != expectedWidth || image.getHeight() != expectedHeight) {
                JOptionPane.showMessageDialog(this,
                        "Розмір зображення не відповідає поточній сітці (" + expectedWidth + "x" + expectedHeight + ")!");
                return false;
            }

            clearGrid();

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int px = c * cellSize + cellSize / 2;
                    int py = r * cellSize + cellSize / 2;

                    int rgb = image.getRGB(px, py);
                    Color pixelColor = new Color(rgb);

                    if (pixelColor.equals(Color.WHITE)) {
                        grid[r][c] = null;
                    } else {
                        grid[r][c] = pixelColor;
                    }
                }
            }

            if (drawPanel != null) {
                drawPanel.repaint();
            }
            return true;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Помилка читання файлу: " + file.getName());
            return false;
        }
    }

    private void saveImage() {

        BufferedImage image = new BufferedImage(
                cols * cellSize,
                rows * cellSize,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g2d = image.createGraphics();

        drawPanel.paintPattern(g2d);

        g2d.dispose();

        JFileChooser fileChooser = new JFileChooser();

        int option = fileChooser.showSaveDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            if (!file.getName().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }

            try {
                ImageIO.write(image, "png", file);

                JOptionPane.showMessageDialog(this,
                        "Збережено!");

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Помилка збереження!");
            }
        }
    }

    private void generatePattern() {
        File file = new File("start.png");
        if (file.exists()) {
            if (loadImage(file)) {
            }
        } else {
            System.out.println("Файл start.png не знайдено!");
        }
    }

    class DrawPanel extends JPanel {

        public DrawPanel() {

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    int col = e.getX() / cellSize;
                    int row = e.getY() / cellSize;

                    paintCell(row, col, selectedColor);

                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintPattern(g);
        }

        public void paintPattern(Graphics g) {

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {

                    int x = c * cellSize;
                    int y = r * cellSize;

                    if (grid[r][c] != null) {
                        g.setColor(grid[r][c]);
                        g.fillRect(x, y, cellSize, cellSize);
                    }

                    g.setColor(Color.LIGHT_GRAY);
                    g.drawRect(x, y, cellSize, cellSize);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}