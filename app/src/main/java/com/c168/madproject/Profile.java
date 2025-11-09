package com.c168.madproject;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "profiles")
public class Profile {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public float height;
    public String heightUnit;
    public float hips;
    public String hipsUnit;
    public float waist;
    public String waistUnit;
    public float inseam;
    public String inseamUnit;
    public float bust;
    public String bustUnit;
    public float underbust;
    public String underbustUnit;
    public float footLength;
    public String footLengthUnit;
    public float footWidth;
    public String footWidthUnit;
}
