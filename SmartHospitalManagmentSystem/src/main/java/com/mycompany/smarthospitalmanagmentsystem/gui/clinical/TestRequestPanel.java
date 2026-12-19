package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.TestRequest;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.TestType;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class TestRequestPanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final String consultationId;

    private JComboBox<TestType> testTypeCombo;
    private JTextArea descriptionArea;

    private JTable testTable;
    private DefaultTableModel tableModel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public TestRequestPanel(
            ClinicalPharmacyFacade facade,
            String consultationId) {

        super(
                "Test Requests",
                "Create and review laboratory and diagnostic test requests."
        );

        this.facade = Objects.requireNonNull(facade);
        this.consultationId = Objects.requireNonNull(consultationId);

        initializeComponents();
        loadRequests();
    }

    private void initializeComponents() {

        createRequestForm();
        createRequestsTable();
    }

    private void createRequestForm() {

        JPanel card = createCard();

        card.setLayout(new GridLayout(0, 1, 8, 8));

        JLabel consultationLabel =
                new JLabel("Consultation: " + consultationId);

        consultationLabel.setFont(UIConstants.FONT_MEDIUM);

        JLabel typeLabel = new JLabel("Test Type");

        testTypeCombo = new JComboBox<>(TestType.values());

        testTypeCombo.setFont(UIConstants.FONT_REGULAR);

        JLabel descriptionLabel = new JLabel("Description");

        descriptionArea = new JTextArea(4, 30);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(UIConstants.FONT_REGULAR);

        JScrollPane descriptionScroll =
                new JScrollPane(descriptionArea);

        PrimaryButton createButton =
                new PrimaryButton("Create Test Request");

        createButton.addActionListener(e -> createRequest());

        card.add(consultationLabel);
        card.add(typeLabel);
        card.add(testTypeCombo);
        card.add(descriptionLabel);
        card.add(descriptionScroll);
        card.add(createButton);

        addSection(card);
    }

    private void createRequestsTable() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Existing Test Requests");

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        String[] columns = {
                "Request ID",
                "Test Type",
                "Description",
                "Request Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        testTable = new JTable(tableModel);

        testTable.setRowHeight(35);
        testTable.setFont(UIConstants.FONT_REGULAR);

        JScrollPane scrollPane = new JScrollPane(testTable);

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        addSection(card);
    }

    private void createRequest() {

        TestType selectedType =
                (TestType) testTypeCombo.getSelectedItem();

        String description = descriptionArea.getText().trim();

        if (selectedType == null) {
            return;
        }

        if (description.isBlank()) {

            MessageDialog.showError(
                    this,
                    "Invalid Data",
                    "Please enter a description for the test request."
            );

            return;
        }

        String requestId = "TR-" + System.currentTimeMillis();

        Result<TestRequest> result =
                facade.createTestRequest(
                        requestId,
                        consultationId,
                        selectedType,
                        description,
                        LocalDateTime.now()
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Creation Failed",
                    "Unable to create test request: " + result.getError()
            );

            return;
        }

        MessageDialog.showSuccess(
                this,
                "Success",
                "Test request created successfully."
        );

        descriptionArea.setText("");

        loadRequests();
    }

    private void loadRequests() {

        Result<List<TestRequest>> result =
                facade.getConsultationTestRequests(consultationId);

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Loading Error",
                    "Unable to retrieve test requests: " + result.getError()
            );

            return;
        }

        tableModel.setRowCount(0);

        for (TestRequest request : result.getValue()) {

            tableModel.addRow(new Object[]{
                    request.getRequestId(),
                    request.getTestType(),
                    request.getDescription(),
                    request.getRequestDate().format(DATE_FORMAT)
            });
        }
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Theme.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                )
        );

        return card;
    }
}