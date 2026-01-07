import java.io.*;
import java.util.*;

abstract class Emp {
    private String name;
    private int empid;

    public Emp(String name, int empid) {
        this.name = name;
        this.empid = empid;
    }

    public String getName() { return name; }
    public int getEmpid() { return empid; }

    public abstract double calpay();
    public abstract String toText(); // formatted text for saving

    public void displayDetails() {
        System.out.println("Employee ID: " + empid);
        System.out.println("Employee Name: " + name);
    }
}

class FullTimeEmp extends Emp {
    private double monthlysal;

    public FullTimeEmp(String name, int empid, double monthlysal) {
        super(name, empid);
        this.monthlysal = monthlysal;
    }

    @Override
    public double calpay() {
        return monthlysal;
    }

    @Override
    public String toText() {
        return "--- Employee Payroll ---\n" +
               "Full-Time Employee\n" +
               "Name: " + getName() + "\n" +
               "ID: " + getEmpid() + "\n" +
               "Monthly Salary: Rs." + monthlysal + "\n";
    }

    public static FullTimeEmp fromText(List<String> lines) {
        String name = lines.get(2).split(": ")[1];
        int empid = Integer.parseInt(lines.get(3).split(": ")[1]);
        double monthlysal = Double.parseDouble(lines.get(4).split(": ")[1].replace("Rs.",""));
        return new FullTimeEmp(name, empid, monthlysal);
    }
}

class PartTimeEmp extends Emp {
    private int hoursworked;
    private double hourlyrate;

    public PartTimeEmp(String name, int empid, int hoursworked, double hourlyrate) {
        super(name, empid);
        this.hoursworked = hoursworked;
        this.hourlyrate = hourlyrate;
    }

    @Override
    public double calpay() {
        return hoursworked * hourlyrate;
    }

    @Override
    public String toText() {
        return "--- Employee Payroll ---\n" +
               "Part-Time Employee\n" +
               "Name: " + getName() + "\n" +
               "ID: " + getEmpid() + "\n" +
               "Hours Worked: " + hoursworked + "\n" +
               "Hourly Rate: Rs." + hourlyrate + "\n" +
               "Pay: Rs." + calpay() + "\n";
    }

    public static PartTimeEmp fromText(List<String> lines) {
        String name = lines.get(2).split(": ")[1];
        int empid = Integer.parseInt(lines.get(3).split(": ")[1]);
        int hours = Integer.parseInt(lines.get(4).split(": ")[1]);
        double rate = Double.parseDouble(lines.get(5).split(": ")[1].replace("Rs.",""));
        return new PartTimeEmp(name, empid, hours, rate);
    }
}

public class Emp_Payroll_System {
    private static Scanner sc = new Scanner(System.in);
    private static ArrayList<Emp> employees = new ArrayList<>();
    private static final String FILE_NAME = "employeesdata.txt";

    public static void main(String[] args) {
        loadData();

        int choice;
        do {
            System.out.println("\n=== Employee Payroll System ===");
            System.out.println("1. Add Employee");
            System.out.println("2. Remove Employee");
            System.out.println("3. View Employee");
            System.out.println("4. View All Employees");
            System.out.println("5. Save & Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: addEmployee(); break;
                case 2: removeEmployee(); break;
                case 3: viewEmployee(); break;
                case 4: viewAllEmployees(); break;
                case 5: saveData(); System.out.println("Data saved. Exiting..."); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addEmployee() {
        sc.nextLine();
        System.out.print("Enter Employee Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Employee ID: ");
        int empid = sc.nextInt();

        System.out.print("Enter Type (1=FullTime, 2=PartTime): ");
        int type = sc.nextInt();

        if (type == 1) {
            System.out.print("Enter Monthly Salary: ");
            double monthlysal = sc.nextDouble();
            employees.add(new FullTimeEmp(name, empid, monthlysal));
        } else {
            System.out.print("Enter Hours Worked: ");
            int hours = sc.nextInt();
            System.out.print("Enter Hourly Rate: ");
            double rate = sc.nextDouble();
            employees.add(new PartTimeEmp(name, empid, hours, rate));
        }
        System.out.println("Employee added successfully!");
    }

    private static void removeEmployee() {
        System.out.print("Enter Employee ID to remove: ");
        int empid = sc.nextInt();
        boolean found = false;
        Iterator<Emp> it = employees.iterator();
        while (it.hasNext()) {
            Emp e = it.next();
            if (e.getEmpid() == empid) {
                it.remove();
                found = true;
                System.out.println("Employee removed successfully!");
                break;
            }
        }
        if (!found) System.out.println("Employee not found!");
    }

    private static void viewEmployee() {
        System.out.print("Enter Employee ID: ");
        int empid = sc.nextInt();
        boolean found = false;
        for (Emp e : employees) {
            if (e.getEmpid() == empid) {
                e.displayDetails();
                System.out.println("Pay: Rs." + e.calpay());
                found = true;
                break;
            }
        }
        if (!found) System.out.println("Employee not found!");
    }

    private static void viewAllEmployees() {
        if (employees.isEmpty()) {
            System.out.println("No employees to display!");
            return;
        }
        for (Emp e : employees) {
            System.out.println("\n-------------------");
            e.displayDetails();
            System.out.println("Pay: Rs." + e.calpay());
        }
    }

    private static void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Emp e : employees) {
                pw.println(e.toText());
                pw.println(); // add blank line between employees
            }
        } catch (IOException ex) {
            System.out.println("Error saving data: " + ex.getMessage());
        }
    }
        private static void loadData() {
        employees.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            List<String> block = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // skip blank lines
                if (line.startsWith("--- Employee Payroll ---")) {
                    if (!block.isEmpty()) {
                        parseBlock(block);
                        block.clear();
                    }
                }
                block.add(line);
            }
            if (!block.isEmpty()) parseBlock(block);
            System.out.println("Data loaded successfully!");
        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh...");
        } catch (IOException ex) {
            System.out.println("Error loading data: " + ex.getMessage());
        }
    }

    private static void parseBlock(List<String> block) {
        if (block.get(1).startsWith("Full-Time")) {
            employees.add(FullTimeEmp.fromText(block));
        } else if (block.get(1).startsWith("Part-Time")) {
            employees.add(PartTimeEmp.fromText(block));
        }
    }
}
