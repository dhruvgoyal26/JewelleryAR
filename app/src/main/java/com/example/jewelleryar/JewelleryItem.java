package com.example.jewelleryar;

public class JewelleryItem {

    private String id;
    private String name;
    private int imageResId; // Resource ID for the jewellery image
    private double weightInGrams;
    private double makingChargePercentage;
    private String metalType; // "Gold" or "Silver"
    private String category; // "earring" or "necklace"
    private boolean isPair;

    public JewelleryItem(String id, String name, int imageResId, double weightInGrams, double makingChargePercentage, String metalType, String category, boolean isPair) {
        this.id = id;
        this.name = name;
        this.imageResId = imageResId;
        this.weightInGrams = weightInGrams;
        this.makingChargePercentage = makingChargePercentage;
        this.metalType = metalType;
        this.category = category;
        this.isPair = isPair;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getImageResId() {
        return imageResId;
    }

    public double getWeightInGrams() {
        return weightInGrams;
    }

    public double getMakingChargePercentage() {
        return makingChargePercentage;
    }

    public String getMetalType() {
        return metalType;
    }

    public String getCategory() {
        return category;
    }

    public boolean isPair() {
        return isPair;
    }
}
