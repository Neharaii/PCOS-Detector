package com.pcos.detector.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.pcos.detector.model.Patient;

@Service
public class PatientServiceImpl implements PatientService {

    private final List<Patient> patientList = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    @Override
    public List<Patient> getAllPatients() {
        return patientList;
    }

    @Override
    public Patient createPatient(Patient patient) {
        long newId = counter.incrementAndGet();
        patient.setId(newId);
        patientList.add(patient);
        return patient;
    }

    @Override
    public Patient updatePatient(Long id, Patient patientDetails) {
        for (Patient patient : patientList) {
            if (patient.getId().equals(id)) {
                // Assuming Patient model has these setters
                patient.setName(patientDetails.getName());
                patient.setAge(patientDetails.getAge());
                patient.setDiagnosis(patientDetails.getDiagnosis());
                return patient;
            }
        }
        return null; // Return null if patient is not found
    }

}