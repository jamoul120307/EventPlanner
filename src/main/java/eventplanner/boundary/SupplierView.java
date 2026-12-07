package eventplanner.boundary;

import eventplanner.client.EventPlannerClient;
import eventplanner.control.SupplierController;
import eventplanner.entity.Supplier;
import eventplanner.protocol.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class SupplierView extends BaseView {
    private final JTextField hostField = new JTextField(12);
    private final JTextField portField = new JTextField(5);
    private final JButton connectButton = new JButton("התחברות");
    private final JButton refreshButton = new JButton("רענון רשימה");
    private final JButton saveButton = new JButton("שמירת פרטי קשר");
    private final JTextField contactField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JLabel statusLabel = new JLabel("לחצו על התחברות לטעינת הספקים.");
    private final JLabel supplierLabel = new JLabel("בחרו ספק מהרשימה");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ספק", "תחום", "עיר", "איש קשר", "טלפון", "דוא״ל"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable supplierTable = new JTable(tableModel);
    private List<Supplier> suppliers = new ArrayList<>();
    private EventPlannerClient client;
    private Supplier selectedSupplier;
    private boolean busy;
    private boolean updatingTable;

    public SupplierView(String host, int port) {
        super("EventPlanner - ניהול ספקים - קבוצה 7");
        hostField.setText(host);
        portField.setText(String.valueOf(port));
        nameControls();
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.add(createConnectionPanel(), BorderLayout.NORTH);
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        supplierTable.setRowHeight(30);
        mainPanel.add(new JScrollPane(supplierTable), BorderLayout.CENTER);
        mainPanel.add(createContactPanel(), BorderLayout.LINE_END);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        for (JTextField field : List.of(hostField, portField, phoneField, emailField)) {
            field.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        }
        connectButton.addActionListener(event -> connectToServer());
        refreshButton.addActionListener(event -> loadSuppliers());
        saveButton.addActionListener(event -> saveContact());
        supplierTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !updatingTable) {
                int row = supplierTable.getSelectedRow();
                displaySupplier(row < 0 ? null : suppliers.get(row));
            }
        });
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (busy) {
                    return;
                }
                EventPlannerClient oldClient = client;
                client = null;
                CompletableFuture.runAsync(() -> closeClient(oldClient));
                dispose();
            }
        });
        setMinimumSize(new Dimension(950, 500));
        setSize(1150, 600);
        setLocationRelativeTo(null);
        updateButtons();
    }

    private JPanel createConnectionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING));
        panel.add(new JLabel("כתובת השרת"));
        panel.add(hostField);
        panel.add(new JLabel("יציאה"));
        panel.add(portField);
        panel.add(connectButton);
        panel.add(refreshButton);
        return panel;
    }

    private JPanel createContactPanel() {
        JPanel fieldsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        fieldsPanel.add(supplierLabel);
        addField(fieldsPanel, "שם איש הקשר", contactField);
        addField(fieldsPanel, "טלפון", phoneField);
        addField(fieldsPanel, "דוא״ל", emailField);
        addField(fieldsPanel, "כתובת", addressField);
        fieldsPanel.add(saveButton);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(fieldsPanel, BorderLayout.NORTH);
        return panel;
    }

    private void addField(JPanel panel, String text, JTextField field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        panel.add(label);
        panel.add(field);
    }

    private void connectToServer() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (host.isEmpty() || port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            statusLabel.setText("הזינו כתובת שרת ויציאה תקינה.");
            return;
        }
        runInBackground(() -> {
            closeClient(client);
            client = new EventPlannerClient(host, port);
            client.openConnection();
            return client.sendRequest(Request.list()).get(15, TimeUnit.SECONDS);
        });
    }

    private void loadSuppliers() {
        runInBackground(() -> client.sendRequest(Request.list()).get(15, TimeUnit.SECONDS));
    }

    private void saveContact() {
        if (selectedSupplier == null) {
            return;
        }
        ContactUpdate update = new ContactUpdate(selectedSupplier.id(), contactField.getText(),
                phoneField.getText(), emailField.getText(), addressField.getText());
        String error = SupplierController.validate(update);
        if (error != null) {
            statusLabel.setText(error);
            return;
        }
        runInBackground(() -> client.sendRequest(Request.update(update)).get(15, TimeUnit.SECONDS));
    }

    // Network requests run off the Swing thread so the window stays responsive.
    private void runInBackground(Callable<Response> task) {
        busy = true;
        statusLabel.setText("מתבצעת פנייה לשרת...");
        updateButtons();
        new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() throws Exception {
                return task.call();
            }
            @Override
            protected void done() {
                try {
                    showResponse(get());
                } catch (Exception exception) {
                    statusLabel.setText("לא התקבלה תשובה. בדקו שהשרת פועל והתחברו מחדש. לאחר ניסיון שמירה, רעננו את הרשימה.");
                } finally {
                    busy = false;
                    updateButtons();
                }
            }
        }.execute();
    }

    @Override
    public void showResponse(Response response) {
        statusLabel.setText(response.message());
        if (!response.success()) {
            return;
        }
        long selectedId = selectedSupplier == null ? -1 : selectedSupplier.id();
        updatingTable = true;
        suppliers = new ArrayList<>(response.suppliers());
        tableModel.setRowCount(0);
        int selectedRow = -1;
        for (int row = 0; row < suppliers.size(); row++) {
            Supplier supplier = suppliers.get(row);
            tableModel.addRow(new Object[]{supplier.name(), supplier.category(), supplier.city(),
                    supplier.contactName(), supplier.phone(), supplier.email()});
            if (supplier.id() == selectedId) {
                selectedRow = row;
            }
        }
        updatingTable = false;
        if (selectedRow >= 0) {
            supplierTable.setRowSelectionInterval(selectedRow, selectedRow);
        } else {
            displaySupplier(null);
        }
    }

    private void displaySupplier(Supplier supplier) {
        selectedSupplier = supplier;
        supplierLabel.setText(supplier == null ? "בחרו ספק מהרשימה" : supplier.name());
        contactField.setText(supplier == null ? "" : supplier.contactName());
        phoneField.setText(supplier == null ? "" : supplier.phone());
        emailField.setText(supplier == null ? "" : supplier.email());
        addressField.setText(supplier == null ? "" : supplier.address());
        updateButtons();
    }

    private void updateButtons() {
        boolean connected = client != null && client.isConnected();
        connectButton.setEnabled(!busy);
        hostField.setEnabled(!busy);
        portField.setEnabled(!busy);
        refreshButton.setEnabled(connected && !busy);
        supplierTable.setEnabled(connected && !busy);
        boolean canEdit = connected && selectedSupplier != null && !busy;
        for (JTextField field : List.of(contactField, phoneField, emailField, addressField)) {
            field.setEnabled(canEdit);
        }
        saveButton.setEnabled(canEdit);
    }

    private void closeClient(EventPlannerClient oldClient) {
        if (oldClient != null) {
            try {
                oldClient.closeConnection();
            } catch (IOException exception) {
                // The connection may already have been closed by the server.
            }
        }
    }

    private void nameControls() {
        hostField.setName("host");
        portField.setName("port");
        connectButton.setName("connect");
        refreshButton.setName("refresh");
        saveButton.setName("save");
        contactField.setName("contactName");
        phoneField.setName("phone");
        emailField.setName("email");
        addressField.setName("address");
        supplierTable.setName("suppliers");
        statusLabel.setName("status");
    }
}
