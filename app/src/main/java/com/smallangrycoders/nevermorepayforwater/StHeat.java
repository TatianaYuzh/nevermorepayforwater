package com.smallangrycoders.nevermorepayforwater;

import java.io.Serializable;

public class StHeat implements Serializable {
    private long id;
    private String isoDate; // store as ISO string YYYY-MM-DD
    private double radiatorTemp;
    private double waterTemp;
    private Double volumeLiters; // nullable

    public StHeat(long id, String isoDate, double radiatorTemp, double waterTemp, Double volumeLiters){
        this.id = id;
        this.isoDate = isoDate;
        this.radiatorTemp = radiatorTemp;
        this.waterTemp = waterTemp;
        this.volumeLiters = volumeLiters;
    }

    public long getId(){ return id; }
    public String getIsoDate(){ return isoDate; }
    public double getRadiatorTemp(){ return radiatorTemp; }
    public double getWaterTemp(){ return waterTemp; }
    public Double getVolumeLiters(){ return volumeLiters; }
}
