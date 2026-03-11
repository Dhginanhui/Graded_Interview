package com.interview.controller;

import com.interview.entity.Candidate;
import com.interview.entity.InterviewDetail;
import com.interview.entity.InterviewResult;
import com.interview.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
@CrossOrigin(origins = "*") // Allow Vue frontend
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startInterview(@RequestBody Candidate candidate) {
        return ResponseEntity.ok(interviewService.startInterview(candidate));
    }

    @PostMapping("/submit-score")
    public ResponseEntity<Void> submitScore(@RequestBody Map<String, Integer> payload) {
        Integer detailId = payload.get("detailId");
        Integer score = payload.get("score");
        interviewService.submitScore(detailId, score);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/finish/{id}")
    public ResponseEntity<InterviewResult> finishInterview(@PathVariable Integer id) {
        return ResponseEntity.ok(interviewService.finishInterview(id));
    }

    @GetMapping("/results")
    public ResponseEntity<List<InterviewResult>> getAllResults() {
        return ResponseEntity.ok(interviewService.getAllResults());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getInterviewData(@PathVariable Integer id) {
        return ResponseEntity.ok(interviewService.getInterviewData(id));
    }

    @GetMapping("/result/{id}")
    public ResponseEntity<InterviewResult> getResultById(@PathVariable Integer id) {
        return ResponseEntity.ok(interviewService.getResultById(id));
    }

    @GetMapping("/details/{id}")
    public ResponseEntity<List<InterviewDetail>> getDetailsByResultId(@PathVariable Integer id) {
        return ResponseEntity.ok(interviewService.getDetailsByResultId(id));
    }

    @PutMapping("/grading/{id}")
    public ResponseEntity<Void> updateGradingResult(@PathVariable Integer id, @RequestBody Map<String, String> payload) {
        String gradingResult = payload.get("gradingResult");
        interviewService.updateGradingResult(id, gradingResult);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/replace-question")
    public ResponseEntity<Map<String, Object>> replaceQuestion(@RequestBody Map<String, String> payload) {
        Integer detailId = Integer.parseInt(payload.get("detailId"));
        String interviewLevel = payload.get("interviewLevel");
        String interviewPosition = payload.get("interviewPosition");
        return ResponseEntity.ok(interviewService.replaceQuestion(detailId, interviewLevel, interviewPosition));
    }
}
