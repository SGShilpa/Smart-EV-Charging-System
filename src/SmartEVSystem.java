import java.util.*;
import java.io.*;

// 👤 USER
class Users {
    int id;
    String name;
    String password;

    Users(int id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }
}

// 🔌 STATION
class ChargingStation {
    int id;
    String name;
    String location;
    int slots;
    int distance;
    List<Integer> ratings = new ArrayList<>();

    ChargingStation(int id, String name, String location, int slots, int distance) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.slots = slots;
        this.distance = distance;
    }

    double avgRating() {
        if (ratings.isEmpty()) return 0;
        int sum = 0;
        for (int r : ratings) sum += r;
        return (double) sum / ratings.size();
    }
}

// 📅 BOOKING
class Booking {
    int userId;
    int stationId;
    String timeSlot;
    int amount;
    Date time;

    Booking(int userId, int stationId, String timeSlot, int amount) {
        this.userId = userId;
        this.stationId = stationId;
        this.timeSlot = timeSlot;
        this.amount = amount;
        this.time = new Date();
    }
}

// 🔋 BATTERY
class Battery {
    int userId;
    int percentage;

    Battery(int userId, int percentage) {
        this.userId = userId;
        this.percentage = percentage;
    }
}

public class SmartEVSystem {

    static Scanner sc = new Scanner(System.in);

    static List<Users> users = new ArrayList<>();
    static List<ChargingStation> stations = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();
    static List<Battery> batteries = new ArrayList<>();

    static int userCounter = 1;

    public static void main(String[] args) {

        loadUsers();

        // Sample stations
        stations.add(new ChargingStation(1, "Station A", "Whitefield", 3, 5));
        stations.add(new ChargingStation(2, "Station B", "Marathahalli", 2, 2));
        stations.add(new ChargingStation(3, "Station C", "KR Puram", 1, 7));

        while (true) {
            System.out.println("\n1.Register\n2.Login\n3.Admin\n4.Exit");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> adminPanel();
                case 4 -> System.exit(0);
            }
        }
    }

    // 💾 SAVE USERS
    static void saveUsers() {
        try {
            FileWriter fw = new FileWriter("users.txt");
            for (Users u : users) {
                fw.write(u.id + "," + u.name + "," + u.password + "\n");
            }
            fw.close();
        } catch (Exception e) {}
    }

    // 📂 LOAD USERS
    static void loadUsers() {
        try {
            File f = new File("users.txt");
            if (!f.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                users.add(new Users(Integer.parseInt(d[0]), d[1], d[2]));
            }
            br.close();
            userCounter = users.size() + 1;

        } catch (Exception e) {}
    }

    // 👤 REGISTER
    static void register() {
        System.out.print("Enter name: ");
        String name = sc.next();

        String pass;
        while (true) {
            System.out.print("Enter password (min 6 chars): ");
            pass = sc.next();
            if (pass.length() >= 6) break;
            System.out.println("Weak password!");
        }

        users.add(new Users(userCounter++, name, pass));
        saveUsers();

        System.out.println("Registered successfully!");
    }

    // 🔐 LOGIN
    static void login() {
        System.out.print("Enter name: ");
        String name = sc.next();

        System.out.print("Enter password: ");
        String pass = sc.next();

        for (Users u : users) {
            if (u.name.equals(name) && u.password.equals(pass)) {
                System.out.println("Login successful!");
                userMenu(u.id);
                return;
            }
        }
        System.out.println("Invalid credentials!");
    }

    // 📱 USER MENU
    static void userMenu(int uid) {
        while (true) {
            System.out.println("\n1.View Stations\n2.Nearest\n3.Book\n4.Battery\n5.Payment\n6.History\n7.Recommend\n8.Logout");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> viewStations();
                case 2 -> nearest();
                case 3 -> book(uid);
                case 4 -> battery(uid);
                case 5 -> payment(uid);
                case 6 -> history(uid);
                case 7 -> recommend(uid);
                case 8 -> { return; }
            }
        }
    }

    // 📍 VIEW STATIONS
    static void viewStations() {
        for (ChargingStation s : stations) {
            System.out.println(s.id + " " + s.name + " | Slots:" + s.slots +
                    " | Distance:" + s.distance + "km | Rating:" + s.avgRating());
        }
    }

    // 📍 NEAREST
    static void nearest() {
        ChargingStation min = stations.get(0);
        for (ChargingStation s : stations) {
            if (s.distance < min.distance) min = s;
        }
        System.out.println("Nearest station: " + min.name);
    }

    // 📅 BOOK
    static void book(int uid) {
        viewStations();

        System.out.print("Enter station id: ");
        int id = sc.nextInt();

        System.out.print("Enter time slot: ");
        String slot = sc.next();

        System.out.print("Enter amount: ");
        int amt = sc.nextInt();

        for (ChargingStation s : stations) {
            if (s.id == id && s.slots > 0) {
                s.slots--;
                bookings.add(new Booking(uid, id, slot, amt));

                System.out.println("Booking successful!");
                System.out.println("📩 Notification: Booking confirmed!");

                return;
            }
        }
        System.out.println("No slots available!");
    }

    // 🔋 BATTERY
    static void battery(int uid) {
        System.out.print("Enter battery %: ");
        int p = sc.nextInt();

        batteries.add(new Battery(uid, p));

        if (p < 20) {
            System.out.println("⚠ Low battery! Please charge soon!");
        }
    }

    // 💳 PAYMENT + BILL
    static void payment(int uid) {
        System.out.print("Enter amount: ");
        int amt = sc.nextInt();

        System.out.println("Payment of ₹" + amt + " successful!");

        try {
            FileWriter fw = new FileWriter("bill.txt", true);
            fw.write("User:" + uid + " Amount:" + amt + " Date:" + new Date() + "\n");
            fw.close();
        } catch (Exception e) {}

        rate();
    }

    // ⭐ RATE
    static void rate() {
        System.out.print("Rate station (1-5): ");
        int r = sc.nextInt();

        stations.get(0).ratings.add(r);
    }

    // 📜 HISTORY
    static void history(int uid) {

        boolean found = false;

        for (Booking b : bookings) {
            if (b.userId == uid) {

                String userName = "";
                for (Users u : users) {
                    if (u.id == uid) userName = u.name;
                }

                ChargingStation station = null;
                for (ChargingStation s : stations) {
                    if (s.id == b.stationId) station = s;
                }

                System.out.println("\n----- HISTORY -----");
                System.out.println("User Name : " + userName);
                System.out.println("Station   : " + station.name);
                System.out.println("Location  : " + station.location);
                System.out.println("Slot      : " + b.timeSlot);
                System.out.println("Amount    : ₹" + b.amount);
                System.out.println("Date      : " + b.time);
                System.out.println("-------------------");

                found = true;
            }
        }

        if (!found) System.out.println("No history found!");
    }

    // 🧠 RECOMMEND
    static void recommend(int uid) {
        int battery = 100;

        for (Battery b : batteries)
            if (b.userId == uid) battery = b.percentage;

        if (battery < 20) nearest();
        else viewStations();
    }

    // 👨‍💼 ADMIN
    static void adminPanel() {
        System.out.print("Enter admin password: ");
        if (!sc.next().equals("admin")) {
            System.out.println("Access denied!");
            return;
        }

        System.out.println("1.Add Station\n2.View Stats");
        int ch = sc.nextInt();

        if (ch == 1) {
            System.out.print("Enter station name: ");
            String n = sc.next();

            stations.add(new ChargingStation(stations.size() + 1, n, "Custom", 3, 5));
            System.out.println("Station added!");
        } else {
            System.out.println("Total Users: " + users.size());
            System.out.println("Total Bookings: " + bookings.size());
        }
    }
}