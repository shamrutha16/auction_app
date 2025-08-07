package com.company;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.*;
import java.util.Vector;

public class Admin {

    private JButton startButton;
    private JLabel timerLabel;
    private JPanel adminPanel;
    private JButton ADDITEMButton;
    private JButton UPDATEITEMButton; // Update button
    private JButton DELETEITEMButton; // Delete button
    private JTable table1;
    private JTextField nameData;
    private JTextField priceData;
    private JTextField path;
    private JButton SELECTIMAGEButton;
    private JLabel imageLabel;
    private JButton CLOSEButton;
    private JTabbedPane tabbedPane;

    public static String adminNameData = "", adminPriceData = "";
    public static ImageIcon adminImageData;

    JFrame adminF = new JFrame();
    Timer timer;
    public static int sec = 60;

    public Admin() {
        // Create a modern looking JPanel
        adminPanel = new JPanel();
        adminPanel.setLayout(new BorderLayout());

        // Create tabbed pane for organizing sections
        tabbedPane = new JTabbedPane();

        // Create components for the item addition tab
        JPanel addItemPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 5, 5, 5); // Padding between components

        nameData = new JTextField(15);
        priceData = new JTextField(15);
        path = new JTextField(15);
        SELECTIMAGEButton = new JButton("Select Image");
        imageLabel = new JLabel();
        ADDITEMButton = new JButton("Add Item");
        UPDATEITEMButton = new JButton("Update Item"); // Update button
        DELETEITEMButton = new JButton("Delete Item"); // Delete button
        startButton = new JButton("Start Timer");
        timerLabel = new JLabel("00:00", JLabel.CENTER);

        // Add Item section fields to the addItemPanel
        c.gridx = 0;
        c.gridy = 0;
        addItemPanel.add(new JLabel("Item Name:"), c);
        c.gridx = 1;
        addItemPanel.add(nameData, c);

        c.gridx = 0;
        c.gridy = 1;
        addItemPanel.add(new JLabel("Item Price:"), c);
        c.gridx = 1;
        addItemPanel.add(priceData, c);

        c.gridx = 0;
        c.gridy = 2;
        addItemPanel.add(new JLabel("Image Path:"), c);
        c.gridx = 1;
        addItemPanel.add(path, c);

        c.gridx = 1;
        c.gridy = 3;
        addItemPanel.add(SELECTIMAGEButton, c);

        c.gridx = 0;
        c.gridy = 4;
        addItemPanel.add(imageLabel, c);
        c.gridwidth = 2;
        c.gridx = 1;
        addItemPanel.add(ADDITEMButton, c);

        c.gridx = 1;
        c.gridy = 5;
        addItemPanel.add(UPDATEITEMButton, c); // Add update button

        c.gridx = 1;
        c.gridy = 6;
        addItemPanel.add(DELETEITEMButton, c); // Add delete button

        c.gridx = 1;
        c.gridy = 7;
        addItemPanel.add(startButton, c);

        c.gridx = 1;
        c.gridy = 8;
        addItemPanel.add(timerLabel, c);

        // Create a table panel for displaying items
        JPanel tablePanel = new JPanel(new BorderLayout());
        table1 = new JTable();
        JScrollPane tableScroll = new JScrollPane(table1);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        // Add tabbed sections
        tabbedPane.addTab("Add Item", addItemPanel);
        tabbedPane.addTab("Item List", tablePanel);

        // Add components to the main panel
        adminPanel.add(tabbedPane, BorderLayout.CENTER);

        // Close button at the bottom
        CLOSEButton = new JButton("Close");
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closePanel.add(CLOSEButton);
        adminPanel.add(closePanel, BorderLayout.SOUTH);

        // Set up JFrame
        adminF.setTitle("Admin Panel");
        adminF.setSize(600, 400);
        adminF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminF.setLocationRelativeTo(null);
        adminF.setContentPane(adminPanel);
        adminF.setVisible(true);

        // Populate table with data
        tableData();

        // Event listeners
        startButton.addActionListener(e -> {
            startTimer();
            timer.start();
        });

        ADDITEMButton.addActionListener(e -> {
            if (nameData.getText().isEmpty() || path.getText().isEmpty() || priceData.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please Fill All Fields to add Record.");
            } else {
                addItemToDatabase();
            }
        });

        UPDATEITEMButton.addActionListener(e -> {
            if (adminNameData.isEmpty() || path.getText().isEmpty() || priceData.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select an item to update.");
            } else {
                updateItemInDatabase();
            }
        });

        DELETEITEMButton.addActionListener(e -> {
            if (adminNameData.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select an item to delete.");
            } else {
                deleteItemFromDatabase();
            }
        });

        SELECTIMAGEButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter("*.IMAGE", "jpg", "png");
            fileChooser.addChoosableFileFilter(filter);

            int result = fileChooser.showSaveDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedImage = fileChooser.getSelectedFile();
                path.setText(selectedImage.getAbsolutePath());
                imageLabel.setIcon(resizeImage(path.getText()));
            }
        });

        CLOSEButton.addActionListener(e -> adminF.dispose());

        table1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                DefaultTableModel dm = (DefaultTableModel) table1.getModel();
                int selectedRow = table1.getSelectedRow();

                adminNameData = dm.getValueAt(selectedRow, 0).toString();
                nameData.setText(adminNameData);

                byte[] img = (byte[]) dm.getValueAt(selectedRow, 1);
                ImageIcon imageIcon = new ImageIcon(img);
                Image imgData = imageIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                adminImageData = new ImageIcon(imgData);
                imageLabel.setIcon(adminImageData);

                adminPriceData = dm.getValueAt(selectedRow, 2).toString();
                priceData.setText(adminPriceData);
            }
        });
    }

    // Method to add item to database
    private void addItemToDatabase() {
        String sql = "INSERT INTO auction (ITEM_NAME, IMAGE, PRICE) VALUES (?, ?, ?)";
        try {
            File f = new File(path.getText());
            InputStream inputStream = new FileInputStream(f);

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, nameData.getText());
            statement.setBlob(2, inputStream);
            statement.setString(3, priceData.getText());
            statement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Details added successfully!");
            resetFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
        tableData();
    }

    // Method to update item in database
    private void updateItemInDatabase() {
        String sql = "UPDATE auction SET ITEM_NAME = ?, IMAGE = ?, PRICE = ? WHERE ITEM_NAME = ?";
        try {
            File f = new File(path.getText());
            InputStream inputStream = new FileInputStream(f);

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, nameData.getText());
            statement.setBlob(2, inputStream);
            statement.setString(3, priceData.getText());
            statement.setString(4, adminNameData);
            statement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Details updated successfully!");
            resetFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
        tableData();
    }

    // Method to delete item from database
    private void deleteItemFromDatabase() {
        String sql = "DELETE FROM auction WHERE ITEM_NAME = ?";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, adminNameData);
            statement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Item deleted successfully!");
            resetFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
        tableData();
    }

    // Method to reset fields
    private void resetFields() {
        nameData.setText("");
        priceData.setText("");
        imageLabel.setIcon(null);
        path.setText("");
        adminNameData = "";
    }

    // Method to resize image
    public ImageIcon resizeImage(String path) {
        ImageIcon myImg = new ImageIcon(path);
        Image image = myImg.getImage();
        Image newImage = image.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        return new ImageIcon(newImage);
    }

    // Method to start the timer
    public void startTimer() {
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sec--;
                if (sec == -1) {
                    timer.stop();
                    tableData();
                } else if (sec >= 0 && sec < 10) {
                    timerLabel.setText("00:0" + sec);
                } else {
                    timerLabel.setText("00:" + sec);
                }
            }
        });
    }

    // Method to retrieve and display table data
    public void tableData() {
        try {
            String query = "SELECT * FROM auction";
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            table1.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    // Method to build table model from ResultSet
    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        Vector<String> columnNames = new Vector<>();
        int columnCount = metaData.getColumnCount();
        for (int column = 1; column <= columnCount; column++) {
            columnNames.add(metaData.getColumnName(column));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> vector = new Vector<>();
            for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                vector.add(rs.getObject(columnIndex));
            }
            data.add(vector);
        }
        return new DefaultTableModel(data, columnNames);
    }

    // Main method
    public static void main(String[] args) {
        new Admin();
    }
}
