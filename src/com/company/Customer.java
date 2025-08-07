package com.company;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class Customer extends Admin {

    private JLabel timerLabel;
    private JPanel customPanel;
    private JTable bidDetails;
    private JTextField bidName;
    private JTextField bidPrice;
    private JButton ADDBIDButton;
    private JLabel itemName;
    private JLabel price;
    private JLabel image;
    private JButton close;

    private String bidder = "";
    private int bid;
    private Timer timer;
    private static int sec;
    JFrame customerF = new JFrame();

    public Customer() {
        customerF.setContentPane(customPanel);
        customerF.pack();
        customerF.setVisible(true);

        sec = Admin.sec;
        startTimer();
        timer.start();

        itemName.setText(Admin.adminNameData);
        price.setText(Admin.adminPriceData);
        image.setIcon(Admin.adminImageData);

        ADDBIDButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBid();
            }
        });

        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                customerF.dispose();
            }
        });
    }

    private void addBid() {
        if (bidName.getText().equals("") || bidPrice.getText().equals("")) {
            JOptionPane.showMessageDialog(null, "Please Fill All Fields to add Record.");
        } else {
            String sql = "INSERT INTO bid (Bidder_Name, Bid) VALUES (?, ?)";
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
                PreparedStatement statement = connection.prepareStatement(sql);
                statement.setString(1, bidName.getText());
                statement.setInt(2, Integer.parseInt(bidPrice.getText()));
                statement.executeUpdate();

                JOptionPane.showMessageDialog(null, "Bid added successfully!");
                bidName.setText("");
                bidPrice.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        }
        tableData();
    }

    private void startTimer() {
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

    public void tableData() {
        try {
            String query = "SELECT * FROM bid";
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/auctionapp", "root", "dffxy061004");
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            bidDetails.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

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
}
