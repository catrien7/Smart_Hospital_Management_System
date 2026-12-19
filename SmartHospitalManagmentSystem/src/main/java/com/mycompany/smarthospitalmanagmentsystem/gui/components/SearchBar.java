package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class SearchBar extends JPanel {

    private final JTextField searchField;

    public SearchBar(String placeholder) {

        setLayout(new BorderLayout(8, 0));
        setBackground(Theme.WHITE);

        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        searchField = new JTextField();
        searchField.setFont(UIConstants.FONT_REGULAR);
        searchField.setBorder(null);

        JLabel searchIcon = new JLabel("⌕");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        searchIcon.setForeground(Theme.TEXT_SECONDARY);

        searchField.setToolTipText(placeholder);

        add(searchIcon, BorderLayout.WEST);
        add(searchField, BorderLayout.CENTER);

        setPreferredSize(new Dimension(280, 42));
    }

    public String getSearchText() {
        return searchField.getText().trim();
    }

    public void setSearchText(String text) {
        searchField.setText(text);
    }

    public JTextField getSearchField() {
        return searchField;
    }
}