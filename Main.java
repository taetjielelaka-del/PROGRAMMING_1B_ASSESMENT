/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.main;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * @author taetjilehutso
 * PROG6112
 */
public class Main {

    
    private static ArrayList<Patient> patients = new ArrayList<>();
    private static ward ward = new ward();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println(" MediCare Hospital - Patient Admission System");
        System.out.println("=============================================");
        System.out.println("Ward Capacity: 20 Beds");

        while (true) {
            showMainMenu();
            int choice = getIntInput("Enter choice: ");
            switch (choice) {
                case 1: patientMenu(); break;
                case 2: bedMenu(); break;
                case 3: reportsMenu(); break;
                case 4:
                    System.out.println("Exiting system. Goodbye!");
                    System.exit(0);
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n===== MAIN MENU =====");
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("4. Exit");
    }

    private static void patientMenu() {
        System.out.println("\n--- Patient Management ---");
        System.out.println("1. Register new patient");
        System.out.println("2. Search patient by ID");
        System.out.println("3. Update patient details");
        System.out.println("4. Delete patient");
        System.out.println("5. Display all patients");
        System.out.println("6. Back to Main");
        System.out.print("Choice: ");
        int c = getIntInput("Choice: ");
        switch (c) {
            case 1: registerPatient(); break;
            case 2: searchPatient(); break;
            case 3: updatePatient(); break;
            case 4: deletePatient(); break;
            case 5: displayAllPatients(); break;
            case 6: return;
            default: System.out.println("Invalid!");
        }
    }

    private static void bedMenu() {
        System.out.println("\n--- Bed Management ---");
        System.out.println("1. Allocate bed to inpatient");
        System.out.println("2. Release bed (discharge)");
        System.out.println("3. Display ward layout");
        System.out.println("4. Display available beds");
        System.out.println("5. Display occupied beds");
        System.out.println("6. Back to Main");
        System.out.print("Choice: ");
        int c = getIntInput("Choice: ");
        switch (c) {
            case 1: allocateBed(); break;
            case 2: releaseBed(); break;
            case 3: ward.displayWardLayout(); break;
            case 4: ward.displayAvailableBeds(); break;
            case 5: ward.displayOccupiedBeds(); break;
            case 6: return;
            default: System.out.println("Invalid!");
        }
    }

    private static void reportsMenu() {
        System.out.println("\n===== WARD REPORTS =====");
        displayAllPatients();
        ward.displayAvailableBeds();
        ward.displayOccupiedBeds();
        System.out.println("Total Registered Patients: " + patients.size());
        System.out.println("Total Occupied Beds: " + ward.getOccupiedCount());
        System.out.printf("Ward Occupancy: %.2f%%\n", ward.getOccupancyPercentage());
    }

    
    public static void registerPatient() {
        System.out.println("\n-- Register Patient --");
        System.out.print("Enter Patient ID: ");
        String id = sc.nextLine().trim();
        
       
        if (findPatientByID(id) != null) {
            System.out.println("ERROR: Patient ID already exists! Preventing duplicate.");
            return;
        }
        System.out.print("First Name: "); String fn = sc.nextLine();
        System.out.print("Last Name: "); String ln = sc.nextLine();
        int age = getIntInput("Age: ");
        System.out.print("Gender: "); String gender = sc.nextLine();
        System.out.print("Medical Condition: "); String cond = sc.nextLine();
        System.out.print("Category (INPATIENT/OUTPATIENT/EMERGENCY): ");
        String catStr = sc.nextLine().toUpperCase();
        
        PatientCategory cat;
        try {
            cat = PatientCategory.valueOf(catStr);
        } catch (Exception e) {
            System.out.println("Invalid category, defaulting to OUTPATIENT");
            cat = PatientCategory.OUTPATIENT;
        }

        
        if (cat == PatientCategory.INPATIENT) {
            System.out.println("Inpatient detected - Must allocate bed later via Bed Management.");
            InPatient ip = new InPatient(id, fn, ln, age, gender, cond, 1, "Not Allocated");
            patients.add(ip);
        } else {
            patients.add(new Patient(id, fn, ln, age, gender, cond, cat));
        }
        System.out.println("Patient registered successfully!");
    }

  
    public static Patient findPatientByID(String id) {
        for (Patient p : patients) {
            if (p.getPatientID().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    private static void searchPatient() {
        System.out.print("Enter Patient ID to search: ");
        String id = sc.nextLine();
        Patient p = findPatientByID(id);
        if (p != null) p.displayDetails();
        else System.out.println("Patient not found.");
    }

    private static void updatePatient() {
        System.out.print("Enter Patient ID to update: ");
        String id = sc.nextLine();
        Patient p = findPatientByID(id);
        if (p == null) { System.out.println("Not found."); return; }
        System.out.print("New First Name (leave blank to keep): "); String fn = sc.nextLine();
        if (!fn.isEmpty()) p.setFirstName(fn);
        System.out.print("New Last Name: "); String ln = sc.nextLine();
        if (!ln.isEmpty()) p.setLastName(ln);
        System.out.print("New Medical Condition: "); String c = sc.nextLine();
        if (!c.isEmpty()) p.setMedicalCondition(c);
        System.out.println("Updated!");
    }

    private static void deletePatient() {
        System.out.print("Enter Patient ID to delete: ");
        String id = sc.nextLine();
        Patient p = findPatientByID(id);
        if (p != null) {
            if (p instanceof InPatient) {
                Bed b = ward.getBedByID(((InPatient) p).getBedNumber());
                if (b != null) b.release();
            }
            patients.remove(p);
            System.out.println("Deleted.");
        } else System.out.println("Not found.");
    }

    public static void displayAllPatients() {
        
        if (patients.isEmpty()) { System.out.println("No patients registered."); return; }
        System.out.println("\n--- All Registered Patients (" + patients.size() + ") ---");
        patients.sort((a,b) -> a.getLastName().compareToIgnoreCase(b.getLastName()));
        for (Patient p : patients) p.displayDetails();
    }


    private static void allocateBed() {
        System.out.print("Enter Inpatient ID to allocate bed: ");
        String id = sc.nextLine();
        Patient p = findPatientByID(id);
        if (p == null) { System.out.println("Patient not found."); return; }
        if (p.getCategory() != PatientCategory.INPATIENT) {
            System.out.println("ERROR: Only INPATIENTS can be allocated a bed.");
            return;
        }
        InPatient ip = (InPatient) p;
        if (!ip.getBedNumber().equals("Not Allocated")) {
            System.out.println("Patient already has bed: " + ip.getBedNumber());
            return;
        }
        Bed available = ward.getNextAvailableBed();
        if (available == null) {
            System.out.println("ERROR: No beds available! Ward is full (20/20).");
            return;
        }
        ward.displayAvailableBeds();
        System.out.print("Enter Bed ID to allocate [" + available.getBedID() + "]: ");
        String bedId = sc.nextLine();
        if (bedId.isEmpty()) bedId = available.getBedID();
        
        Bed selected = ward.getBedByID(bedId);
        if (selected == null || selected.isOccupied()) {
            System.out.println("ERROR: Bed invalid or already occupied!");
            return;
        }
        selected.occupy(id);
        ip.setBedNumber(selected.getBedID());
        System.out.println("SUCCESS: Bed " + selected.getBedID() + " allocated to " + id);
    }

    private static void releaseBed() {
        System.out.print("Enter Bed ID to release (e.g., B01): ");
        String bedId = sc.nextLine();
        Bed b = ward.getBedByID(bedId);
        if (b == null) { System.out.println("Invalid Bed ID"); return; }
        if (!b.isOccupied()) { System.out.println("Bed already empty."); return; }
        
        Patient p = findPatientByID(b.getPatientID());
        if (p instanceof InPatient) ((InPatient)p).setBedNumber("Not Allocated");
        
        b.release();
        System.out.println("Bed " + bedId + " released.");
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) { 
            System.out.print("Enter a valid number: "); 
            sc.next(); 
        }
        int val = sc.nextInt();
        sc.nextLine();
        return val;
    }
}
    
