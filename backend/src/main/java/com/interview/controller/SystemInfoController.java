package com.interview.controller;

import com.interview.entity.SystemInfo;
import com.interview.service.SystemInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system-infos")
@CrossOrigin(origins = "*")
public class SystemInfoController {

    @Autowired
    private SystemInfoService systemInfoService;

    @GetMapping
    public ResponseEntity<List<SystemInfo>> getAllSystemInfos() {
        return ResponseEntity.ok(systemInfoService.getAllSystemInfos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SystemInfo> getSystemInfoById(@PathVariable Integer id) {
        return ResponseEntity.ok(systemInfoService.getSystemInfoById(id));
    }

    @PostMapping
    public ResponseEntity<SystemInfo> saveSystemInfo(@RequestBody SystemInfo systemInfo) {
        return ResponseEntity.ok(systemInfoService.saveSystemInfo(systemInfo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SystemInfo> updateSystemInfo(@PathVariable Integer id, @RequestBody SystemInfo systemInfo) {
        systemInfo.setId(id);
        return ResponseEntity.ok(systemInfoService.saveSystemInfo(systemInfo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSystemInfo(@PathVariable Integer id) {
        systemInfoService.deleteSystemInfo(id);
        return ResponseEntity.ok().build();
    }
}
