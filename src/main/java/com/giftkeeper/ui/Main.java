package com.giftkeeper.ui;

import javax.swing.SwingUtilities;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GiftKeeperApp app = new GiftKeeperApp();
            app.show(); // مهم: يجعلها visible فعلياً
        });
    }
}
