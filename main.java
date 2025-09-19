import java.sql.*;
import java.util.Scanner;

public class LeaveSystem {
    static Connection conn;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/leave_management", 
                "root", 
                "yourpassword" // change to your MySQL password
            );

            User user = login();
            if (user != null) {
                if (user.role.equals("employee")) {
                    employeeMenu(user);
                } else if (user.role.equals("manager")) {
                    managerMenu();
                }
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class User {
        int empId;
        String name;
        String role;
        User(int id, String n, String r) {
            empId = id; name = n; role = r;
        }
    }

    static User login() throws SQLException {
        System.out.print("Enter username: ");
        String uname = sc.nextLine();
        System.out.print("Enter password: ");
        String pwd = sc.nextLine();

        PreparedStatement pst = conn.prepareStatement(
            "SELECT emp_id, name, role FROM employees WHERE username=? AND password=?"
        );
        pst.setString(1, uname);
        pst.setString(2, pwd);

        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            System.out.println("\nWelcome " + rs.getString("name") + " (" + rs.getString("role") + ")\n");
            return new User(rs.getInt("emp_id"), rs.getString("name"), rs.getString("role"));
        } else {
            System.out.println("Invalid login.\n");
            return null;
        }
    }

    static void employeeMenu(User user) throws SQLException {
        while (true) {
            System.out.println("1. Apply Leave\n2. View My Leaves\n3. Logout");
            System.out.print("Enter choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            if (ch == 1) {
                applyLeave(user.empId);
            } else if (ch == 2) {
                viewMyLeaves(user.empId);
            } else {
                break;
            }
        }
    }

    static void managerMenu() throws SQLException {
        while (true) {
            System.out.println("1. View Pending Leaves\n2. Approve/Reject Leave\n3. Logout");
            System.out.print("Enter choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            if (ch == 1) {
                viewPendingLeaves();
            } else if (ch == 2) {
                approveRejectLeave();
            } else {
                break;
            }
        }
    }

    static void applyLeave(int empId) throws SQLException {
        System.out.print("Enter start date (YYYY-MM-DD): ");
        String start = sc.nextLine();
        System.out.print("Enter end date (YYYY-MM-DD): ");
        String end = sc.nextLine();

        PreparedStatement pst = conn.prepareStatement(
            "INSERT INTO leave_requests (emp_id, start_date, end_date) VALUES (?,?,?)"
        );
        pst.setInt(1, empId);
        pst.setString(2, start);
        pst.setString(3, end);
        pst.executeUpdate();

        System.out.println("Leave request submitted!\n");
    }

    static void viewMyLeaves(int empId) throws SQLException {
        PreparedStatement pst = conn.prepareStatement(
            "SELECT leave_id, start_date, end_date, status FROM leave_requests WHERE emp_id=?"
        );
        pst.setInt(1, empId);
        ResultSet rs = pst.executeQuery();

        System.out.println("\nYour Leave Requests:");
        while (rs.next()) {
            System.out.println("ID:" + rs.getInt("leave_id") + " | " +
                               rs.getString("start_date") + " to " + rs.getString("end_date") +
                               " | Status: " + rs.getString("status"));
        }
        System.out.println();
    }

    static void viewPendingLeaves() throws SQLException {
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT l.leave_id, e.name, l.start_date, l.end_date, l.status " +
            "FROM leave_requests l JOIN employees e ON l.emp_id=e.emp_id " +
            "WHERE l.status='Pending'"
        );

        System.out.println("\nPending Leave Requests:");
        while (rs.next()) {
            System.out.println("LeaveID:" + rs.getInt("leave_id") + " | Employee:" + rs.getString("name") +
                               " | " + rs.getString("start_date") + " to " + rs.getString("end_date") +
                               " | Status:" + rs.getString("status"));
        }
        System.out.println();
    }

    static void approveRejectLeave() throws SQLException {
        System.out.print("Enter Leave ID to review: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Approve or Reject? (A/R): ");
        String d = sc.nextLine().toUpperCase();

        String status = d.equals("A") ? "Approved" : "Rejected";
        PreparedStatement pst = conn.prepareStatement(
            "UPDATE leave_requests SET status=? WHERE leave_id=?"
        );
        pst.setString(1, status);
        pst.setInt(2, id);
        pst.executeUpdate();

        System.out.println("Leave request " + status + "!\n");
    }
}
