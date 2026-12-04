package com.example.jobtracker.service;

import com.example.jobtracker.model.JobApplication;

import java.util.List;

public class CsvExporter {
    public String export(List<JobApplication> applications) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("id,company,position,status,applicationDate\n");
        for (JobApplication application : applications) {
            stringBuilder.append(application.getId()).append(",").
                    append(application.getCompany()).append(",")
                    .append(application.getPosition()).append(",")
                    .append(application.getStatus()).append(",")
                    .append(application.getApplicationDate()).append("\n");
        }
        return stringBuilder.toString();
    }
}
