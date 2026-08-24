/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

/**
 *
 * @author taetjilehutso
 */
public class ward {
    private Bed[] beds;
    private final int TOTAL_BEDS = 20;

    public ward() {
        beds = new Bed[TOTAL_BEDS];
        for (int i = 0; i < TOTAL_BEDS; i++) {
            
            String bedId = String.format("B%02d", i + 1);
            beds[i] = new Bed(bedId);
        }
    }

    public void displayWardLayout() {
        System.out.println("\n--- WARD LAYOUT (4 x 5) ---");
        for (int i = 0; i < TOTAL_BEDS; i++) {
            String status = beds[i].isOccupied()? "[" + beds[i].getBedID() + ":X]" : "[" + beds[i].getBedID() + ":O]";
            System.out.print(status + " ");
            if ((i + 1) % 5 == 0) System.out.println();
        }
        System.out.println("O = Available, X = Occupied");
    }

    public void displayAvailableBeds() {
        System.out.println("\nAvailable Beds:");
        boolean found = false;
        for (Bed b : beds) {
            if (!b.isOccupied()) {
                System.out.print(b.getBedID() + " ");
                found = true;
            }
        }
        if (!found) System.out.println("No beds available!");
        System.out.println();
    }

    public void displayOccupiedBeds() {
        System.out.println("\nOccupied Beds:");
        boolean found = false;
        for (Bed b : beds) {
            if (b.isOccupied()) {
                System.out.println(b.getBedID() + " -> Patient: " + b.getPatientID());
                found = true;
            }
        }
        if (!found) System.out.println("All beds are free.");
    }

    public Bed getBedByID(String bedID) {
        for (Bed b : beds) {
            if (b.getBedID().equalsIgnoreCase(bedID)) return b;
        }
        return null;
    }

    public Bed getNextAvailableBed() {
        for (Bed b : beds) {
            if (!b.isOccupied()) return b;
        }
        return null;
    }

    public int getOccupiedCount() {
        int count = 0;
        for (Bed b : beds) if (b.isOccupied()) count++;
        return count;
    }

    public double getOccupancyPercentage() {
        return (getOccupiedCount() * 100.0) / TOTAL_BEDS;
    }
}

