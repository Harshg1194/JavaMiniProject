import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;

public class BloodBankDB {
    private static final String URL =
        "jdbc:mysql://localhost:3306/blood_bank?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initDatabase() throws SQLException {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS donors (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "age INT NOT NULL, " +
                "gender VARCHAR(20) NOT NULL, " +
                "blood_group VARCHAR(5) NOT NULL, " +
                "phone VARCHAR(20) NOT NULL, " +
                "city VARCHAR(80) NOT NULL)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS blood_inventory (" +
                "blood_group VARCHAR(5) PRIMARY KEY, " +
                "units INT NOT NULL DEFAULT 0)"
            );

            st.executeUpdate(
                "INSERT IGNORE INTO blood_inventory (blood_group, units) VALUES " +
                "('A+', 0), ('A-', 0), ('B+', 0), ('B-', 0), " +
                "('AB+', 0), ('AB-', 0), ('O+', 0), ('O-', 0)"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS blood_requests (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "patient_name VARCHAR(100) NOT NULL, " +
                "blood_group VARCHAR(5) NOT NULL, " +
                "units INT NOT NULL, " +
                "hospital VARCHAR(100) NOT NULL, " +
                "phone VARCHAR(20) NOT NULL, " +
                "status VARCHAR(20) NOT NULL)"
            );
        }
    }

    public static int addDonor(String name, int age, String gender, String bloodGroup,
                               String phone, String city, int unitsDonated) throws SQLException {
        String sql = "INSERT INTO donors (name, age, gender, blood_group, phone, city) VALUES (?, ?, ?, ?, ?, ?)";
        int donorId = -1;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, bloodGroup);
            ps.setString(5, phone);
            ps.setString(6, city);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    donorId = keys.getInt(1);
                }
            }
        }

        if (unitsDonated > 0) {
            addStock(bloodGroup, unitsDonated);
        }
        return donorId;
    }

    public static ArrayList<Donor> getAllDonors() throws SQLException {
        ArrayList<Donor> list = new ArrayList<>();
        String sql = "SELECT id, name, age, gender, blood_group, phone, city FROM donors ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(readDonor(rs));
            }
        }
        return list;
    }

    public static Donor findDonorById(int id) throws SQLException {
        String sql = "SELECT id, name, age, gender, blood_group, phone, city FROM donors WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readDonor(rs);
                }
            }
        }
        return null;
    }

    public static ArrayList<Donor> searchDonorsByBloodGroup(String bloodGroup) throws SQLException {
        ArrayList<Donor> list = new ArrayList<>();
        String sql = "SELECT id, name, age, gender, blood_group, phone, city FROM donors WHERE UPPER(blood_group) = UPPER(?) ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readDonor(rs));
                }
            }
        }
        return list;
    }

    public static ArrayList<Donor> searchDonorsByName(String name) throws SQLException {
        ArrayList<Donor> list = new ArrayList<>();
        String sql = "SELECT id, name, age, gender, blood_group, phone, city FROM donors WHERE LOWER(name) LIKE ? ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + name.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readDonor(rs));
                }
            }
        }
        return list;
    }

    public static boolean updateDonor(Donor donor) throws SQLException {
        String sql = "UPDATE donors SET name = ?, age = ?, gender = ?, blood_group = ?, phone = ?, city = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, donor.getName());
            ps.setInt(2, donor.getAge());
            ps.setString(3, donor.getGender());
            ps.setString(4, donor.getBloodGroup());
            ps.setString(5, donor.getPhone());
            ps.setString(6, donor.getCity());
            ps.setInt(7, donor.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean deleteDonor(int id) throws SQLException {
        String sql = "DELETE FROM donors WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public static HashMap<String, Integer> getInventory() throws SQLException {
        HashMap<String, Integer> map = new HashMap<>();
        String sql = "SELECT blood_group, units FROM blood_inventory";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("blood_group"), rs.getInt("units"));
            }
        }
        return map;
    }

    public static int getAvailableUnits(String bloodGroup) throws SQLException {
        String sql = "SELECT units FROM blood_inventory WHERE blood_group = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("units");
                }
            }
        }
        return 0;
    }

    public static void addStock(String bloodGroup, int units) throws SQLException {
        String sql = "UPDATE blood_inventory SET units = units + ? WHERE blood_group = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, units);
            ps.setString(2, bloodGroup);
            ps.executeUpdate();
        }
    }

    public static String createRequest(String patientName, String bloodGroup, int units,
                                       String hospital, String phone) throws SQLException {
        String status = deductStock(bloodGroup, units) ? "FULFILLED" : "PENDING";

        String sql = "INSERT INTO blood_requests (patient_name, blood_group, units, hospital, phone, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patientName);
            ps.setString(2, bloodGroup);
            ps.setInt(3, units);
            ps.setString(4, hospital);
            ps.setString(5, phone);
            ps.setString(6, status);
            ps.executeUpdate();
        }
        return status;
    }

    public static ArrayList<BloodRequest> getAllRequests() throws SQLException {
        ArrayList<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT id, patient_name, blood_group, units, hospital, phone, status FROM blood_requests ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new BloodRequest(
                        rs.getInt("id"),
                        rs.getString("patient_name"),
                        rs.getString("blood_group"),
                        rs.getInt("units"),
                        rs.getString("hospital"),
                        rs.getString("phone"),
                        rs.getString("status")
                ));
            }
        }
        return list;
    }

    public static boolean fulfillPendingRequest(int requestId) throws SQLException {
        String selectSql = "SELECT blood_group, units, status FROM blood_requests WHERE id = ?";
        String bloodGroup;
        int units;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {

            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                if (!"PENDING".equals(rs.getString("status"))) {
                    return false;
                }
                bloodGroup = rs.getString("blood_group");
                units = rs.getInt("units");
            }
        }

        if (!deductStock(bloodGroup, units)) {
            return false;
        }

        String updateSql = "UPDATE blood_requests SET status = 'FULFILLED' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {

            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        }
    }

    private static boolean deductStock(String bloodGroup, int units) throws SQLException {
        String sql = "UPDATE blood_inventory SET units = units - ? WHERE blood_group = ? AND units >= ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, units);
            ps.setString(2, bloodGroup);
            ps.setInt(3, units);
            return ps.executeUpdate() > 0;
        }
    }

    private static Donor readDonor(ResultSet rs) throws SQLException {
        return new Donor(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("blood_group"),
                rs.getString("phone"),
                rs.getString("city")
        );
    }
}
