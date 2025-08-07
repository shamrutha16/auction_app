package com.company;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainScreen {
    private JButton CUSTOMERButton;
    private JButton ADMINButton;
    private JPanel auctionPanel;
    private JFrame auctionF = new JFrame();

    public MainScreen() {
        auctionF.setContentPane(auctionPanel);
        auctionF.pack();
        auctionF.setVisible(true);

        CUSTOMERButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Customer();  // Navigate to Customer screen
            }
        });

        ADMINButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Admin();  // Navigate to Admin screen
            }
        });
    }
}
