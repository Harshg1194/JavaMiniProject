import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class BloodBankGUI extends JFrame {
    private static final String[] BLOOD_GROUPS = {
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private DefaultTableModel viewDonorsModel;
    private DefaultTableModel searchDonorsModel;
    private DefaultTableModel deleteDonorsModel;
    private DefaultTableModel inventoryModel;
    private DefaultTableModel requestsModel;
    private JTable requestsTable;

    public BloodBankGUI() {
        setTitle("Blood Bank Management System");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMenuPanel(), BorderLayout.WEST);

        contentPanel.add(createRegisterDonorPanel(), "REGISTER");
        contentPanel.add(createViewDonorsPanel(), "VIEW_DONORS");
        contentPanel.add(createSearchDonorPanel(), "SEARCH");
        contentPanel.add(createUpdateDonorPanel(), "UPDATE");
        contentPanel.add(createDeleteDonorPanel(), "DELETE");
        contentPanel.add(createInventoryPanel(), "INVENTORY");
        contentPanel.add(createRequestBloodPanel(), "REQUEST");
        contentPanel.add(createViewRequestsPanel(), "VIEW_REQUESTS");

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "REGISTER");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(new Color(170, 25, 25));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("BLOOD BANK SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        header.add(title);
        return header;
    }

    private JPanel createMenuPanel() {
        JPanel menu = new JPanel(new GridLayout(9, 1, 6, 8));
        menu.setPreferredSize(new Dimension(210, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        menu.setBackground(new Color(242, 242, 242));

        JButton btnRegister = new JButton("1. Register Donor");
        JButton btnViewDonors = new JButton("2. View All Donors");
        JButton btnSearch = new JButton("3. Search Donor");
        JButton btnUpdate = new JButton("4. Update Donor");
        JButton btnDelete = new JButton("5. Delete Donor");
        JButton btnInventory = new JButton("6. Blood Inventory");
        JButton btnRequest = new JButton("7. Request Blood");
        JButton btnViewRequests = new JButton("8. View Blood Requests");
        JButton btnExit = new JButton("9. Exit");

        btnRegister.addActionListener(e -> cardLayout.show(contentPanel, "REGISTER"));
        btnViewDonors.addActionListener(e -> {
            loadAllDonors(viewDonorsModel);
            cardLayout.show(contentPanel, "VIEW_DONORS");
        });
        btnSearch.addActionListener(e -> cardLayout.show(contentPanel, "SEARCH"));
        btnUpdate.addActionListener(e -> cardLayout.show(contentPanel, "UPDATE"));
        btnDelete.addActionListener(e -> {
            loadAllDonors(deleteDonorsModel);
            cardLayout.show(contentPanel, "DELETE");
        });
        btnInventory.addActionListener(e -> {
            refreshInventoryTable();
            cardLayout.show(contentPanel, "INVENTORY");
        });
        btnRequest.addActionListener(e -> cardLayout.show(contentPanel, "REQUEST"));
        btnViewRequests.addActionListener(e -> {
            refreshRequestsTable();
            cardLayout.show(contentPanel, "VIEW_REQUESTS");
        });
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Exit Blood Bank System?", "Exit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });

        menu.add(btnRegister);
        menu.add(btnViewDonors);
        menu.add(btnSearch);
        menu.add(btnUpdate);
        menu.add(btnDelete);
        menu.add(btnInventory);
        menu.add(btnRequest);
        menu.add(btnViewRequests);
        menu.add(btnExit);

        return menu;
    }

    private JPanel createRegisterDonorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("Register Donor");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 12));
        JTextField txtName = new JTextField();
        JTextField txtAge = new JTextField();
        JComboBox<String> cmbGender = new JComboBox<>(new String[] { "M", "F", "Other" });
        JComboBox<String> cmbBloodGroup = new JComboBox<>(BLOOD_GROUPS);
        JTextField txtPhone = new JTextField();
        JTextField txtCity = new JTextField();
        JTextField txtUnits = new JTextField("1");

        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Age (18-65):"));
        form.add(txtAge);
        form.add(new JLabel("Gender:"));
        form.add(cmbGender);
        form.add(new JLabel("Blood Group:"));
        form.add(cmbBloodGroup);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("City:"));
        form.add(txtCity);
        form.add(new JLabel("Units Donated:"));
        form.add(txtUnits);

        panel.add(form, BorderLayout.CENTER);

        JButton btnSave = new JButton("Register Donor");
        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String city = txtCity.getText().trim();
            if (name.isEmpty() || phone.isEmpty() || city.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            int age;
            int units;
            try {
                age = Integer.parseInt(txtAge.getText().trim());
                units = Integer.parseInt(txtUnits.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age and Units must be valid numbers.");
                return;
            }

            if (age < 18 || age > 65) {
                JOptionPane.showMessageDialog(this, "Donor age must be between 18 and 65.");
                return;
            }
            if (units < 0) {
                units = 0;
            }

            String gender = (String) cmbGender.getSelectedItem();
            String bg = (String) cmbBloodGroup.getSelectedItem();

            try {
                int donorId = BloodBankDB.addDonor(name, age, gender, bg, phone, city, units);
                JOptionPane.showMessageDialog(this, "Donor registered! Assigned ID: " + donorId);
                txtName.setText("");
                txtAge.setText("");
                txtPhone.setText("");
                txtCity.setText("");
                txtUnits.setText("1");
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnSave);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createViewDonorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel("All Registered Donors");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        viewDonorsModel = createDonorTableModel();
        JTable table = new JTable(viewDonorsModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadAllDonors(viewDonorsModel));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnRefresh);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSearchDonorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cmbType = new JComboBox<>(new String[] { "By ID", "By Blood Group", "By Name" });
        JTextField txtQuery = new JTextField(16);
        JButton btnSearch = new JButton("Search");

        top.add(new JLabel("Search:"));
        top.add(cmbType);
        top.add(txtQuery);
        top.add(btnSearch);
        panel.add(top, BorderLayout.NORTH);

        searchDonorsModel = createDonorTableModel();
        JTable table = new JTable(searchDonorsModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> {
            String query = txtQuery.getText().trim();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a search value.");
                return;
            }

            try {
                ArrayList<Donor> results = new ArrayList<>();
                int type = cmbType.getSelectedIndex();

                if (type == 0) {
                    int id;
                    try {
                        id = Integer.parseInt(query);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Enter a valid numeric ID.");
                        return;
                    }
                    Donor d = BloodBankDB.findDonorById(id);
                    if (d != null) {
                        results.add(d);
                    }
                } else if (type == 1) {
                    results = BloodBankDB.searchDonorsByBloodGroup(query);
                } else {
                    results = BloodBankDB.searchDonorsByName(query);
                }

                refreshDonorTable(searchDonorsModel, results);
                if (results.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No matching donors found.");
                }
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        return panel;
    }

    private JPanel createUpdateDonorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtId = new JTextField(8);
        JButton btnLoad = new JButton("Load Donor");
        top.add(new JLabel("Donor ID:"));
        top.add(txtId);
        top.add(btnLoad);
        panel.add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 12));
        JTextField txtName = new JTextField();
        JTextField txtAge = new JTextField();
        JComboBox<String> cmbGender = new JComboBox<>(new String[] { "M", "F", "Other" });
        JComboBox<String> cmbBloodGroup = new JComboBox<>(BLOOD_GROUPS);
        JTextField txtPhone = new JTextField();
        JTextField txtCity = new JTextField();

        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Age (18-65):"));
        form.add(txtAge);
        form.add(new JLabel("Gender:"));
        form.add(cmbGender);
        form.add(new JLabel("Blood Group:"));
        form.add(cmbBloodGroup);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("City:"));
        form.add(txtCity);
        panel.add(form, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> {
            Donor d = parseAndFindDonor(txtId.getText().trim());
            if (d == null) {
                return;
            }
            txtName.setText(d.getName());
            txtAge.setText(String.valueOf(d.getAge()));
            cmbGender.setSelectedItem(d.getGender());
            cmbBloodGroup.setSelectedItem(d.getBloodGroup());
            txtPhone.setText(d.getPhone());
            txtCity.setText(d.getCity());
        });

        JButton btnUpdate = new JButton("Update Donor");
        btnUpdate.addActionListener(e -> {
            Donor d = parseAndFindDonor(txtId.getText().trim());
            if (d == null) {
                return;
            }

            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String city = txtCity.getText().trim();
            if (name.isEmpty() || phone.isEmpty() || city.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name, Phone, and City cannot be empty.");
                return;
            }

            int age;
            try {
                age = Integer.parseInt(txtAge.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid age.");
                return;
            }
            if (age < 18 || age > 65) {
                JOptionPane.showMessageDialog(this, "Age must be between 18 and 65.");
                return;
            }

            d.setName(name);
            d.setAge(age);
            d.setGender((String) cmbGender.getSelectedItem());
            d.setBloodGroup((String) cmbBloodGroup.getSelectedItem());
            d.setPhone(phone);
            d.setCity(city);

            try {
                if (BloodBankDB.updateDonor(d)) {
                    JOptionPane.showMessageDialog(this, "Donor updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update donor.");
                }
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnUpdate);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDeleteDonorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtId = new JTextField(8);
        JButton btnDelete = new JButton("Delete Donor");
        top.add(new JLabel("Enter Donor ID to Delete:"));
        top.add(txtId);
        top.add(btnDelete);
        panel.add(top, BorderLayout.NORTH);

        deleteDonorsModel = createDonorTableModel();
        JTable table = new JTable(deleteDonorsModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnDelete.addActionListener(e -> {
            Donor d = parseAndFindDonor(txtId.getText().trim());
            if (d == null) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete " + d.getName() + " (ID: " + d.getId() + ")?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    if (BloodBankDB.deleteDonor(d.getId())) {
                        loadAllDonors(deleteDonorsModel);
                        txtId.setText("");
                        JOptionPane.showMessageDialog(this, "Donor deleted successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete donor.");
                    }
                } catch (SQLException ex) {
                    showDbError(ex);
                }
            }
        });

        return panel;
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel("Blood Inventory");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        inventoryModel = new DefaultTableModel(new String[] { "Blood Group", "Available Units" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(inventoryModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cmbBg = new JComboBox<>(BLOOD_GROUPS);
        JTextField txtUnits = new JTextField(6);
        JButton btnAdd = new JButton("Add Stock");

        bottom.add(new JLabel("Blood Group:"));
        bottom.add(cmbBg);
        bottom.add(new JLabel("Units:"));
        bottom.add(txtUnits);
        bottom.add(btnAdd);

        btnAdd.addActionListener(e -> {
            int units;
            try {
                units = Integer.parseInt(txtUnits.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid number of units.");
                return;
            }
            if (units <= 0) {
                JOptionPane.showMessageDialog(this, "Units must be greater than 0.");
                return;
            }

            String bg = (String) cmbBg.getSelectedItem();
            try {
                BloodBankDB.addStock(bg, units);
                int total = BloodBankDB.getAvailableUnits(bg);
                refreshInventoryTable();
                txtUnits.setText("");
                JOptionPane.showMessageDialog(this, "Stock updated! " + bg + " now has " + total + " units.");
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRequestBloodPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("Request Blood");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 14));
        JTextField txtPatient = new JTextField();
        JComboBox<String> cmbBg = new JComboBox<>(BLOOD_GROUPS);
        JTextField txtUnits = new JTextField();
        JTextField txtHospital = new JTextField();
        JTextField txtPhone = new JTextField();

        form.add(new JLabel("Patient Name:"));
        form.add(txtPatient);
        form.add(new JLabel("Blood Group Needed:"));
        form.add(cmbBg);
        form.add(new JLabel("Units Needed:"));
        form.add(txtUnits);
        form.add(new JLabel("Hospital Name:"));
        form.add(txtHospital);
        form.add(new JLabel("Contact Phone:"));
        form.add(txtPhone);
        panel.add(form, BorderLayout.CENTER);

        JButton btnSubmit = new JButton("Submit Request");
        btnSubmit.addActionListener(e -> {
            String patient = txtPatient.getText().trim();
            String hospital = txtHospital.getText().trim();
            String phone = txtPhone.getText().trim();
            if (patient.isEmpty() || hospital.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            int units;
            try {
                units = Integer.parseInt(txtUnits.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Units must be a valid number.");
                return;
            }
            if (units <= 0) {
                JOptionPane.showMessageDialog(this, "Units must be greater than 0.");
                return;
            }

            String bg = (String) cmbBg.getSelectedItem();
            try {
                int available = BloodBankDB.getAvailableUnits(bg);
                String status = BloodBankDB.createRequest(patient, bg, units, hospital, phone);
                if ("FULFILLED".equals(status)) {
                    JOptionPane.showMessageDialog(this,
                            "Request fulfilled! " + units + " unit(s) of " + bg + " issued.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Not enough stock (" + available + " available). Request saved as PENDING.");
                }

                txtPatient.setText("");
                txtUnits.setText("");
                txtHospital.setText("");
                txtPhone.setText("");
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnSubmit);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createViewRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel("Blood Requests");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        requestsModel = new DefaultTableModel(
                new String[] { "ID", "Patient", "Group", "Units", "Hospital", "Phone", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestsTable = new JTable(requestsModel);
        panel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);

        JButton btnFulfill = new JButton("Fulfill Selected Pending");
        btnFulfill.addActionListener(e -> {
            int row = requestsTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a request row first.");
                return;
            }

            int reqId = (int) requestsModel.getValueAt(row, 0);
            String status = (String) requestsModel.getValueAt(row, 6);
            if (!"PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this, "Only PENDING requests can be fulfilled.");
                return;
            }

            try {
                if (BloodBankDB.fulfillPendingRequest(reqId)) {
                    refreshRequestsTable();
                    JOptionPane.showMessageDialog(this, "Request #" + reqId + " fulfilled!");
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient stock to fulfill request #" + reqId + ".");
                }
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshRequestsTable());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnFulfill);
        bottom.add(btnRefresh);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel createDonorTableModel() {
        return new DefaultTableModel(
                new String[] { "ID", "Name", "Age", "Gender", "Group", "Phone", "City" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void loadAllDonors(DefaultTableModel model) {
        try {
            refreshDonorTable(model, BloodBankDB.getAllDonors());
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void refreshDonorTable(DefaultTableModel model, ArrayList<Donor> list) {
        model.setRowCount(0);
        for (Donor d : list) {
            model.addRow(new Object[] {
                    d.getId(), d.getName(), d.getAge(), d.getGender(),
                    d.getBloodGroup(), d.getPhone(), d.getCity()
            });
        }
    }

    private void refreshInventoryTable() {
        try {
            HashMap<String, Integer> inventory = BloodBankDB.getInventory();
            inventoryModel.setRowCount(0);
            for (String bg : BLOOD_GROUPS) {
                inventoryModel.addRow(new Object[] { bg, inventory.getOrDefault(bg, 0) });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void refreshRequestsTable() {
        try {
            ArrayList<BloodRequest> requests = BloodBankDB.getAllRequests();
            requestsModel.setRowCount(0);
            for (BloodRequest r : requests) {
                requestsModel.addRow(new Object[] {
                        r.getId(), r.getPatientName(), r.getBloodGroup(),
                        r.getUnits(), r.getHospital(), r.getPhone(), r.getStatus()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private Donor parseAndFindDonor(String idText) {
        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric Donor ID.");
            return null;
        }
        try {
            Donor d = BloodBankDB.findDonorById(id);
            if (d == null) {
                JOptionPane.showMessageDialog(this, "Donor not found!");
            }
            return d;
        } catch (SQLException ex) {
            showDbError(ex);
            return null;
        }
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            BloodBankDB.initDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Database connection failed! Make sure MySQL is running in XAMPP.\n" + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            new BloodBankGUI().setVisible(true);
        });
    }
}
