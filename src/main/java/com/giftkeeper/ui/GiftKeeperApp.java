package com.giftkeeper.ui;

import javax.swing.*;
import java.awt.*;

public class GiftKeeperApp {

  private final JFrame frame;

  private final DefaultListModel<String> giftListModel;
  private final JList<String> giftList;

  private final JButton loadDemoButton;
  private final JButton clearButton;

  public GiftKeeperApp() {
    this.frame = new JFrame("GiftKeeper");
    frame.setName("mainFrame"); // مهم للاختبار
    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    this.giftListModel = new DefaultListModel<>();
    this.giftList = new JList<>(giftListModel);
    giftList.setName("giftList"); // مهم للاختبار

    this.loadDemoButton = new JButton("Load Demo");
    loadDemoButton.setName("loadDemoButton"); // مهم للاختبار

    this.clearButton = new JButton("Clear");
    clearButton.setName("clearButton"); // مهم للاختبار

    // Actions (demo ثابت الآن)
    loadDemoButton.addActionListener(e -> {
      giftListModel.clear();
      giftListModel.addElement("Chocolate");
      giftListModel.addElement("Book");
    });

    clearButton.addActionListener(e -> giftListModel.clear());

    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
    top.add(loadDemoButton);
    top.add(clearButton);

    frame.getContentPane().setLayout(new BorderLayout());
    frame.getContentPane().add(top, BorderLayout.NORTH);
    frame.getContentPane().add(new JScrollPane(giftList), BorderLayout.CENTER);

    frame.setSize(420, 260);
    frame.setLocationRelativeTo(null);
  }

  public void show() {
    frame.setVisible(true);
  }

  public JFrame frame() {
    return frame;
  }
}
