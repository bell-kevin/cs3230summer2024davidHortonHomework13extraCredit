package com.weber.cs3230.adminapp;

import com.weber.cs3230.adminapp.api.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class AlexaAdminApp {
    private static final List<IntentDetail> intents = new ArrayList<>();
    private static JTable table;
    private static DefaultTableModel model;
    private static volatile long lastClickTime = System.currentTimeMillis();
    private static ApiClient apiClient = new ApiClient();
    private static JFrame frame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog();
            loginDialog.setVisible(true);
        });
    }



    public static void startLockoutThread() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30_000);
                } catch (InterruptedException e){
                    e.printStackTrace();
                }
                if (System.currentTimeMillis() - lastClickTime >= 10 * 60 * 1000) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "You need to sign in again.");
                        new LoginDialog().setVisible(true);
                    });
                    break;
                }
            }
        }).start();
    }

    public static JComponent createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(new JLabel("Kevin's Alexa Admin Utility"), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);
        return mainPanel;
    }

    private static JComponent createTablePanel() {
        String[] columnNames = {"Intent Name", "Date Added"};
        model = new DefaultTableModel(getTableData(), columnNames);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        table.setFillsViewportHeight(true);
        return scrollPane;
    }

    private static Object[][] getTableData() {
        List<IntentDetail> intentList = intents;
        Object[][] data = new Object[intentList.size()][2];

        for (int i = 0; i < intentList.size(); i++) {
            data[i][0] = intentList.get(i).getName();
            data[i][1] = intentList.get(i).getDateAdded();
        }

        return data;
    }


    public static void refreshTableData() {
        if (frame != null) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        new SwingWorker<IntentDetailList, Void>() {
            @Override
            protected IntentDetailList doInBackground() {
                return apiClient.getIntents();
            }

            @Override
            protected void done() {
                if (frame != null) {
                    frame.setCursor(Cursor.getDefaultCursor());
                }
                try {
                    IntentDetailList intentList = get();
                    intents.clear();
                    intents.addAll(intentList.getIntents());
                    SwingUtilities.invokeLater(() -> model.setDataVector(getTableData(), new String[]{"Intent Name", "Date Added"}));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Failed to refresh intents", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }




    private static JButton createButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> {
            lastClickTime = System.currentTimeMillis();
            action.run();
        });
        return button;
    }

    private static JComponent createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        JButton addButton = createButton("Add Row", AlexaAdminApp::addRow);
        buttonPanel.add(addButton);
        JButton deleteButton = createButton("Delete Row", AlexaAdminApp::deleteRow);
        buttonPanel.add(deleteButton);
        JButton editIntentButton = createButton("Edit Intent", AlexaAdminApp::editIntent);
        buttonPanel.add(editIntentButton);
        JButton editAnswersButton = createButton("Edit Answers", AlexaAdminApp::editAnswers);
        buttonPanel.add(editAnswersButton);
        JButton metricsButton = createButton("Show Metrics", AlexaAdminApp::showMetrics);
        buttonPanel.add(metricsButton);
        return buttonPanel;
    }

    public static JButton createLoginButton(JDialog loginDialog, JTextField usernameField, JPasswordField passwordField) {
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            loginDialog.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)); // Set cursor on loginDialog
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return apiClient.validateCreds(username, password);
                }

                @Override
                protected void done() {
                    loginDialog.setCursor(Cursor.getDefaultCursor()); // Reset cursor on loginDialog
                    try {
                        if (get()) {
                            loginDialog.dispose();
                            frame = new MainFrame(); // Assign MainFrame to frame variable
                            frame.setVisible(true);
                            startLockoutThread();
                        } else {
                            JOptionPane.showMessageDialog(loginDialog, "Invalid credentials", "Error", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(loginDialog, "Failed to validate credentials", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });
        passwordField.addActionListener(e -> loginButton.doClick());
        return loginButton;
    }



    private static void addRow() {
        String intentName = JOptionPane.showInputDialog("Enter Intent Name");
        if (intentName != null) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));  // Set cursor on the frame
            new SwingWorker<IntentDetail, Void>() {
                @Override
                protected IntentDetail doInBackground() {
                    return apiClient.saveNewIntent(intentName);
                }

                @Override
                protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());  // Reset cursor on the frame
                    try {
                        IntentDetail newIntent = get();
                        intents.add(newIntent);
                        SwingUtilities.invokeLater(() -> model.setDataVector(getTableData(), new String[]{"Intent Name", "Date Added"}));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Failed to add new intent", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    private static void deleteRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            IntentDetail intent = intents.get(selectedRow);
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));  // Set cursor on the frame
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    apiClient.deleteIntent(intent.getIntentID());
                    return true;
                }

                @Override
                protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());  // Reset cursor on the frame
                    try {
                        if (get()) {
                            intents.remove(selectedRow);
                            SwingUtilities.invokeLater(() -> model.setDataVector(getTableData(), new String[]{"Intent Name", "Date Added"}));
                        } else {
                            JOptionPane.showMessageDialog(frame, "The intent could not be deleted", "Warning", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Failed to delete intent", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }

            }.execute();
        }
    }

    private static void editIntent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            String newIntentName = JOptionPane.showInputDialog("Enter New Intent Name");
            if (newIntentName != null) {
                IntentDetail intent = intents.get(selectedRow);
                frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));  // Set cursor on the frame
                new SwingWorker<IntentDetail, Void>() {
                    @Override
                    protected IntentDetail doInBackground() {
                        return apiClient.updateIntent(intent.getIntentID(), newIntentName);
                    }

                    @Override
                    protected void done() {
                        frame.setCursor(Cursor.getDefaultCursor());  // Reset cursor on the frame
                        try {
                            IntentDetail updatedIntent = get();
                            intents.set(selectedRow, updatedIntent);
                            SwingUtilities.invokeLater(() -> model.setDataVector(getTableData(), new String[]{"Intent Name", "Date Added"}));
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(frame, "Failed to update intent", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        }
    }

    private static void showMetrics() {
        try {
            MetricDetailList metrics = apiClient.getMetrics();
            displayMetrics(metrics);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to retrieve metrics", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private static void displayMetrics(MetricDetailList metrics) {
        String[] columnNames = {"Event Name", "Count", "Most Recent Date"};
        Object[][] data = new Object[metrics.getMetrics().size()][3];
        for (int i = 0; i < metrics.getMetrics().size(); i++) {
            MetricDetail metric = metrics.getMetrics().get(i);
            data[i][0] = metric.getEventName();
            data[i][1] = metric.getCount();
            data[i][2] = metric.getMostRecentDate();
        }

        JTable metricsTable = new JTable(data, columnNames);
        JOptionPane.showMessageDialog(null, new JScrollPane(metricsTable), "Metrics", JOptionPane.INFORMATION_MESSAGE);
    }


    private static void editAnswers() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            IntentDetail intent = intents.get(selectedRow);
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<IntentAnswerList, Void>() {
                @Override
                protected IntentAnswerList doInBackground() {
                    return apiClient.getAnswers(intent.getIntentID());
                }

                @Override
                protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        IntentAnswerList answers = get();
                        JDialog answerDialog = new JDialog(frame, "Answers", true);
                        answerDialog.setPreferredSize(new Dimension(300, 400));
                        DefaultListModel<IntentAnswer> listModel = new DefaultListModel<>();
                        for (IntentAnswer answer : answers.getAnswers()) {
                            listModel.addElement(answer);
                        }
                        JList<IntentAnswer> answerList = new JList<>(listModel);
                        answerDialog.add(new JScrollPane(answerList), BorderLayout.CENTER);
                        JPanel buttonPanel = new JPanel();

                        // Add button
                        JButton addButton = new JButton("Add");
                        addButton.addActionListener(e -> {
                            String newAnswer = JOptionPane.showInputDialog("Enter New Answer");
                            if (newAnswer != null) {
                                answerDialog.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                                new SwingWorker<IntentAnswer, Void>() {
                                    @Override
                                    protected IntentAnswer doInBackground() {
                                        return apiClient.saveNewAnswer(intent.getIntentID(), newAnswer);
                                    }

                                    @Override
                                    protected void done() {
                                        answerDialog.setCursor(Cursor.getDefaultCursor());
                                        try {
                                            IntentAnswer newAns = get();
                                            listModel.addElement(newAns);
                                        } catch (Exception ex) {
                                            JOptionPane.showMessageDialog(null, "Failed to add new answer", "Error", JOptionPane.ERROR_MESSAGE);
                                        }
                                    }
                                }.execute();
                            }
                        });
                        buttonPanel.add(addButton);

                        // Delete button
                        JButton deleteButton = new JButton("Delete");
                        deleteButton.addActionListener(e -> {
                            int selectedAnswerIndex = answerList.getSelectedIndex();
                            if (selectedAnswerIndex != -1) {
                                IntentAnswer selectedAnswer = answerList.getSelectedValue();
                                answerDialog.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                                new SwingWorker<Boolean, Void>() {
                                    @Override
                                    protected Boolean doInBackground() {
                                        apiClient.deleteAnswer(intent.getIntentID(), selectedAnswer.getAnswerID());
                                        return true;
                                    }

                                    @Override
                                    protected void done() {
                                        answerDialog.setCursor(Cursor.getDefaultCursor());
                                        try {
                                            if (get()) {
                                                listModel.remove(selectedAnswerIndex);
                                            } else {
                                                JOptionPane.showMessageDialog(null, "The answer could not be deleted", "Warning", JOptionPane.WARNING_MESSAGE);
                                            }
                                        } catch (Exception ex) {
                                            JOptionPane.showMessageDialog(null, "Failed to delete answer", "Error", JOptionPane.ERROR_MESSAGE);
                                        }
                                    }
                                }.execute();
                            }
                        });
                        buttonPanel.add(deleteButton);

                        // Edit button
                        JButton editButton = new JButton("Edit");
                        editButton.addActionListener(e -> {
                            int selectedAnswerIndex = answerList.getSelectedIndex();
                            if (selectedAnswerIndex != -1) {
                                IntentAnswer selectedAnswer = answerList.getSelectedValue();
                                String newText = JOptionPane.showInputDialog("Edit Answer", selectedAnswer.getText());
                                if (newText != null && !newText.isEmpty()) {
                                    answerDialog.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                                    new SwingWorker<IntentAnswer, Void>() {
                                        @Override
                                        protected IntentAnswer doInBackground() {
                                            return apiClient.updateAnswer(intent.getIntentID(), selectedAnswer.getAnswerID(), newText);
                                        }

                                        @Override
                                        protected void done() {
                                            answerDialog.setCursor(Cursor.getDefaultCursor());
                                            try {
                                                IntentAnswer updatedAnswer = get();
                                                listModel.set(selectedAnswerIndex, updatedAnswer);
                                            } catch (Exception ex) {
                                                JOptionPane.showMessageDialog(null, "Failed to update answer", "Error", JOptionPane.ERROR_MESSAGE);
                                            }
                                        }
                                    }.execute();
                                }
                            }
                        });
                        buttonPanel.add(editButton);

                        answerDialog.add(buttonPanel, BorderLayout.SOUTH);
                        answerDialog.pack();
                        answerDialog.setLocationRelativeTo(null);
                        answerDialog.setVisible(true);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Failed to load answers", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

}