package com.interview.service;

import com.interview.entity.Candidate;
import java.util.List;

public interface CandidateService {
    List<Candidate> getAllCandidates();
    Candidate getCandidateById(Integer id);
    Candidate saveCandidate(Candidate candidate);
    void deleteCandidate(Integer id);
}
