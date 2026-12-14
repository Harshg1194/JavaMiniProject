import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Main {
    private static final String[] BLOOD_GROUPS = {
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            BloodBankDB.initDatabase();
        } catch (SQLException e) {
            System.out.println("Database connection failed! Make sure MySQL is running in XAMPP.");
            System.out.println("Error: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println();
            System.out.println("================================");
            System.out.println("       BLOOD BANK SYSTEM");
            System.out.println("================================");
            System.out.println();
            System.out.println("1. Register Donor");
            System.out.println("2. View All Donors");
            System.out.println("3. Search Donor");
            System.out.println("4. Update Donor");
            System.out.println("5. Delete Donor");
            System.out.println("6. Blood Inventory");
            System.out.println("7. Request Blood");
            System.out.println("8. View Blood Requests");
            System.out.println("9. Exit");
            System.out.println();
            System.out.print("Enter your choice: ");

            int choice = readInt();
            System.out.println();

            try {
                switch (choice) {
                    case 1:
                        registerDonor();
                        break;
                    case 2:
                        viewAllDonors();
                        break;
                    case 3:
                        searchDonor();
                        break;
                    case 4:
                        updateDonor();
                        break;
                    case 5:
                        deleteDonor();
                        break;
                    case 6:
                        bloodInventory();
                        break;
                    case 7:
                        requestBlood();
                        break;
                    case 8:
                        viewBloodRequests();
                        break;
                    case 9:
                        System.out.println("Exiting Blood Bank System. Goodbye!");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice! Please enter 1 to 9.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void registerDonor() throws SQLException {
        System.out.println("--- Register Donor ---");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Age: ");
        int age = readInt();
        if (age < 18 || age > 65) {
            System.out.println("Donor age must be between 18 and 65.");
            return;
        }

        System.out.print("Gender (M/F/Other): ");
        String gender = sc.nextLine().trim();

        String bloodGroup = readBloodGroup("Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");

        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();

        System.out.print("City: ");
        String city = sc.nextLine().trim();

        System.out.print("Units Donated: ");
        int units = readInt();
        if (units < 0) {
            units = 0;
        }

        int donorId = BloodBankDB.addDonor(name, age, gender, bloodGroup, phone, city, units);
        System.out.println("Donor registered successfully! Donor ID: " + donorId);
    }

    private static void viewAllDonors() throws SQLException {
        System.out.println("--- All Donors ---");
        ArrayList<Donor> donors = BloodBankDB.getAllDonors();
        if (donors.isEmpty()) {
            System.out.println("No donors registered yet.");
            return;
        }

        printDonorHeader();
        for (Donor d : donors) {
            printDonorRow(d);
        }
    }

    private static void searchDonor() throws SQLException {
        System.out.println("--- Search Donor ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Blood Group");
        System.out.println("3. Search by Name");
        System.out.print("Enter option: ");
        int opt = readInt();

        ArrayList<Donor> results = new ArrayList<>();

        if (opt == 1) {
            System.out.print("Enter Donor ID: ");
            int id = readInt();
            Donor d = BloodBankDB.findDonorById(id);
            if (d != null) {
                results.add(d);
            }
        } else if (opt == 2) {
            String bg = readBloodGroup("Enter Blood Group: ");
            results = BloodBankDB.searchDonorsByBloodGroup(bg);
        } else if (opt == 3) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();
            results = BloodBankDB.searchDonorsByName(name);
        } else {
            System.out.println("Invalid option.");
            return;
        }

        if (results.isEmpty()) {
            System.out.println("No matching donors found.");
        } else {
            printDonorHeader();
            for (Donor d : results) {
                printDonorRow(d);
            }
        }
    }

    private static void updateDonor() throws SQLException {
        System.out.println("--- Update Donor ---");
        System.out.print("Enter Donor ID: ");
        int id = readInt();

        Donor d = BloodBankDB.findDonorById(id);
        if (d == null) {
            System.out.println("Donor not found!");
            return;
        }

        System.out.println("Leave blank to keep existing value.");

        System.out.print("New Name (" + d.getName() + "): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) {
            d.setName(name);
        }

        System.out.print("New Age (" + d.getAge() + "): ");
        String ageInput = sc.nextLine().trim();
        if (!ageInput.isEmpty()) {
            try {
                int age = Integer.parseInt(ageInput);
                if (age >= 18 && age <= 65) {
                    d.setAge(age);
                } else {
                    System.out.println("Age must be 18-65. Keeping old age.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid age. Keeping old age.");
            }
        }

        System.out.print("New Gender (" + d.getGender() + "): ");
        String gender = sc.nextLine().trim();
        if (!gender.isEmpty()) {
            d.setGender(gender);
        }

        System.out.print("New Blood Group (" + d.getBloodGroup() + "): ");
        String bg = sc.nextLine().trim().toUpperCase();
        if (!bg.isEmpty()) {
            if (isValidBloodGroup(bg)) {
                d.setBloodGroup(bg);
            } else {
                System.out.println("Invalid blood group. Keeping old blood group.");
            }
        }

        System.out.print("New Phone (" + d.getPhone() + "): ");
        String phone = sc.nextLine().trim();
        if (!phone.isEmpty()) {
            d.setPhone(phone);
        }

        System.out.print("New City (" + d.getCity() + "): ");
        String city = sc.nextLine().trim();
        if (!city.isEmpty()) {
            d.setCity(city);
        }

        if (BloodBankDB.updateDonor(d)) {
            System.out.println("Donor updated successfully!");
        } else {
            System.out.println("Failed to update donor.");
        }
    }

    private static void deleteDonor() throws SQLException {
        System.out.println("--- Delete Donor ---");
        System.out.print("Enter Donor ID: ");
        int id = readInt();

        Donor d = BloodBankDB.findDonorById(id);
        if (d == null) {
            System.out.println("Donor not found!");
            return;
        }

        System.out.print("Are you sure you want to delete " + d.getName() + "? (y/n): ");
        String confirm = sc.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            if (BloodBankDB.deleteDonor(id)) {
                System.out.println("Donor deleted successfully!");
            } else {
                System.out.println("Failed to delete donor.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private static void bloodInventory() throws SQLException {
        System.out.println("--- Blood Inventory ---");
        HashMap<String, Integer> inventory = BloodBankDB.getInventory();
        System.out.printf("%-12s %-10s%n", "Blood Group", "Units");
        System.out.println("----------------------");
        for (String bg : BLOOD_GROUPS) {
            System.out.printf("%-12s %-10d%n", bg, inventory.getOrDefault(bg, 0));
        }

        System.out.print("\nDo you want to add stock? (y/n): ");
        String ans = sc.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            String bg = readBloodGroup("Enter Blood Group: ");
            System.out.print("Enter Units to add: ");
            int units = readInt();
            if (units > 0) {
                BloodBankDB.addStock(bg, units);
                int total = BloodBankDB.getAvailableUnits(bg);
                System.out.println("Stock updated! " + bg + " now has " + total + " units.");
            } else {
                System.out.println("Units must be greater than 0.");
            }
        }
    }

    private static void requestBlood() throws SQLException {
        System.out.println("--- Request Blood ---");
        System.out.print("Patient Name: ");
        String patientName = sc.nextLine().trim();

        String bloodGroup = readBloodGroup("Blood Group Needed: ");

        System.out.print("Units Needed: ");
        int units = readInt();
        if (units <= 0) {
            System.out.println("Units must be greater than 0.");
            return;
        }

        System.out.print("Hospital Name: ");
        String hospital = sc.nextLine().trim();

        System.out.print("Contact Phone: ");
        String phone = sc.nextLine().trim();

        int available = BloodBankDB.getAvailableUnits(bloodGroup);
        String status = BloodBankDB.createRequest(patientName, bloodGroup, units, hospital, phone);
        if ("FULFILLED".equals(status)) {
            System.out.println("Request fulfilled! " + units + " unit(s) of " + bloodGroup + " issued.");
        } else {
            System.out.println("Not enough stock (" + available + " available). Request saved as PENDING.");
        }
    }

    private static void viewBloodRequests() throws SQLException {
        System.out.println("--- Blood Requests ---");
        ArrayList<BloodRequest> requests = BloodBankDB.getAllRequests();
        if (requests.isEmpty()) {
            System.out.println("No blood requests found.");
            return;
        }

        System.out.printf("%-4s %-18s %-6s %-6s %-18s %-13s %-10s%n",
                "ID", "Patient", "Group", "Units", "Hospital", "Phone", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        for (BloodRequest r : requests) {
            System.out.printf("%-4d %-18s %-6s %-6d %-18s %-13s %-10s%n",
                    r.getId(), r.getPatientName(), r.getBloodGroup(),
                    r.getUnits(), r.getHospital(), r.getPhone(), r.getStatus());
        }
    }

    private static void printDonorHeader() {
        System.out.printf("%-4s %-18s %-4s %-7s %-6s %-13s %-14s%n",
                "ID", "Name", "Age", "Gender", "Group", "Phone", "City");
        System.out.println("-----------------------------------------------------------------------");
    }

    private static void printDonorRow(Donor d) {
        System.out.printf("%-4d %-18s %-4d %-7s %-6s %-13s %-14s%n",
                d.getId(), d.getName(), d.getAge(), d.getGender(),
                d.getBloodGroup(), d.getPhone(), d.getCity());
    }

    private static int readInt() {
        while (true) {
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static String readBloodGroup(String prompt) {
        while (true) {
            System.out.print(prompt);
            String bg = sc.nextLine().trim().toUpperCase();
            if (isValidBloodGroup(bg)) {
                return bg;
            }
            System.out.println("Invalid blood group! Try A+, A-, B+, B-, AB+, AB-, O+, or O-.");
        }
    }

    private static boolean isValidBloodGroup(String bg) {
        for (String valid : BLOOD_GROUPS) {
            if (valid.equals(bg)) {
                return true;
            }
        }
        return false;
    }
}
