package com.pcos.detector.service;

import java.util.List;

import com.pcos.detector.model.Patient;

public interface PatientService {
    Patient createPatient(Patient patient);
    List<Patient> getAllPatients();
    Patient updatePatient(Long id, Patient patient);
}
