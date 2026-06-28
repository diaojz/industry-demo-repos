package com.zykj.his.service;

import com.zykj.his.domain.Patient;

import java.util.List;

public interface PatientService {

    Patient getById(Long id);

    List<Patient> search(String keyword);

    Long createPatient(Patient patient);

    void updatePatient(Patient patient);
}
