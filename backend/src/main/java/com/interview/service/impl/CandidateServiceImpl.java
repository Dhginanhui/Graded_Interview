package com.interview.service.impl;

import com.interview.entity.Candidate;
import com.interview.mapper.CandidateMapper;
import com.interview.service.CandidateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {

    @Autowired
    private CandidateMapper candidateMapper;

    @Override
    public List<Candidate> getAllCandidates() {
        return candidateMapper.selectAll();
    }

    @Override
    public Candidate getCandidateById(Integer id) {
        return candidateMapper.selectById(id);
    }

    @Override
    public Candidate saveCandidate(Candidate candidate) {
        if (candidate.getId() == null) {
            candidateMapper.insert(candidate);
        } else {
            candidateMapper.update(candidate);
        }
        return candidate;
    }

    @Override
    public void deleteCandidate(Integer id) {
        candidateMapper.delete(id);
    }
}
