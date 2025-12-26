package com.pcos.detector.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pcos.detector.model.Patient;
import com.pcos.detector.service.PatientService;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // GET all patients
    @GetMapping
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    // POST a new patient
    @PostMapping
    public Patient createPatient(@RequestBody Patient patient) {
        return patientService.createPatient(patient);
    }

    // Optional: root mapping
    @GetMapping("/hello")
    public String hello() {
        return "PCOS Detector API is running!";
    }
    @PutMapping("/{id}")
    public Patient updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
    return patientService.updatePatient(id, patient);
}
    // POST /patients/predict
    @PostMapping("/predict")
    public String predictPCOS(@RequestBody Patient patient) {
    // Dummy logic: agar age > 25 hai toh PCOS detected else Normal
    if (patient.getAge() > 25) {
        return "PCOS Detected";
    } else {
        return "Normal";
    }
}


}
