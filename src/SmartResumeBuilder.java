import java.util.*;
import java.io.*;

// 📄 Resume Model
class Resume {
    String name, email, phone;
    List<String> skills;
    String education;
    List<String> projects;
    String experience;
    String template;

    Resume(String name, String email, String phone,
           List<String> skills, String education,
           List<String> projects, String experience, String template) {

        this.name = name;
        this.email = email;
        this.phone = phone;
        this.skills = skills;
        this.education = education;
        this.projects = projects;
        this.experience = experience;
        this.template = template;
    }
}

public class SmartResumeBuilder {

    static Scanner sc = new Scanner(System.in);
    static List<Resume> resumes = new ArrayList<>();

    public static void main(String[] args) {

        load();

        while (true) {
            System.out.println("\n==== SMART RESUME BUILDER ====");
            System.out.println("1.Create Resume");
            System.out.println("2.View Resumes");
            System.out.println("3.Search");
            System.out.println("4.Edit");
            System.out.println("5.Delete");
            System.out.println("6.Export Resume");
            System.out.println("7.Exit");

            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> create();
                case 2 -> view();
                case 3 -> search();
                case 4 -> edit();
                case 5 -> delete();
                case 6 -> exportResume();
                case 7 -> System.exit(0);
            }
        }
    }

    // 📝 CREATE
    static void create() {
        sc.nextLine();

        System.out.print("Name: ");
        String name = sc.nextLine();

        String email;
        while (true) {
            System.out.print("Email: ");
            email = sc.nextLine();
            if (email.contains("@")) break;
            System.out.println("Invalid email!");
        }

        System.out.print("Phone: ");
        String phone = sc.nextLine();

        // Skills
        List<String> skills = new ArrayList<>();
        System.out.println("Enter skills (type 'done' to stop):");
        while (true) {
            String s = sc.nextLine();
            if (s.equalsIgnoreCase("done")) break;
            skills.add(s);
        }

        System.out.print("Education: ");
        String edu = sc.nextLine();

        // Projects
        List<String> projects = new ArrayList<>();
        System.out.println("Enter projects (type 'done'):");
        while (true) {
            String p = sc.nextLine();
            if (p.equalsIgnoreCase("done")) break;
            projects.add(p);
        }

        System.out.print("Experience: ");
        String exp = sc.nextLine();

        System.out.println("Choose Template: 1.Simple 2.Professional");
        String template = (sc.nextInt() == 1) ? "Simple" : "Professional";

        resumes.add(new Resume(name, email, phone, skills, edu, projects, exp, template));
        save();

        System.out.println("✅ Resume Created!");
    }

    // 👀 VIEW
    static void view() {
        for (int i = 0; i < resumes.size(); i++) {
            print(resumes.get(i), i);
        }
    }

    // 🔍 SEARCH
    static void search() {
        sc.nextLine();
        System.out.print("Enter name: ");
        String name = sc.nextLine();

        for (Resume r : resumes) {
            if (r.name.equalsIgnoreCase(name)) {
                print(r, 0);
                return;
            }
        }
        System.out.println("Not found!");
    }

    // ✏ EDIT
    static void edit() {
        view();
        System.out.print("Enter index: ");
        int i = sc.nextInt();

        if (i < 0 || i >= resumes.size()) return;

        sc.nextLine();
        System.out.print("New Experience: ");
        resumes.get(i).experience = sc.nextLine();

        save();
        System.out.println("Updated!");
    }

    // ❌ DELETE
    static void delete() {
        view();
        System.out.print("Enter index: ");
        int i = sc.nextInt();

        if (i < 0 || i >= resumes.size()) return;

        resumes.remove(i);
        save();
        System.out.println("Deleted!");
    }

    // 📤 EXPORT
    static void exportResume() {
        view();
        System.out.print("Enter index to export: ");
        int i = sc.nextInt();

        if (i < 0 || i >= resumes.size()) return;

        Resume r = resumes.get(i);

        try {
            FileWriter fw = new FileWriter(r.name + "_resume.txt");

            fw.write("====== RESUME ======\n");
            fw.write("Name: " + r.name + "\n");
            fw.write("Email: " + r.email + "\n");
            fw.write("Phone: " + r.phone + "\n\n");

            fw.write("SKILLS:\n");
            for (String s : r.skills) fw.write("- " + s + "\n");

            fw.write("\nEDUCATION:\n" + r.education + "\n");

            fw.write("\nPROJECTS:\n");
            for (String p : r.projects) fw.write("- " + p + "\n");

            fw.write("\nEXPERIENCE:\n" + r.experience + "\n");

            fw.close();
            System.out.println("✅ Exported successfully!");

        } catch (Exception e) {
            System.out.println("Error exporting!");
        }
    }

    // 💾 SAVE
    static void save() {
        try {
            FileWriter fw = new FileWriter("data.txt");

            for (Resume r : resumes) {
                fw.write(r.name + "|" + r.email + "|" + r.phone + "|" +
                        String.join(",", r.skills) + "|" +
                        r.education + "|" +
                        String.join(",", r.projects) + "|" +
                        r.experience + "|" + r.template + "\n");
            }

            fw.close();
        } catch (Exception e) {}
    }

    // 📂 LOAD
    static void load() {
        try {
            File f = new File("data.txt");
            if (!f.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");

                resumes.add(new Resume(
                        d[0], d[1], d[2],
                        Arrays.asList(d[3].split(",")),
                        d[4],
                        Arrays.asList(d[5].split(",")),
                        d[6], d[7]
                ));
            }
            br.close();
        } catch (Exception e) {}
    }

    // 🖨 PRINT
    static void print(Resume r, int i) {
        System.out.println("\n--- Resume [" + i + "] ---");
        System.out.println("Name: " + r.name);
        System.out.println("Email: " + r.email);
        System.out.println("Template: " + r.template);
    }
}