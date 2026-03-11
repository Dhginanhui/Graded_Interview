package com.interview.service;

import com.interview.entity.SystemInfo;
import java.util.List;

public interface SystemInfoService {
    List<SystemInfo> getAllSystemInfos();
    SystemInfo getSystemInfoById(Integer id);
    SystemInfo saveSystemInfo(SystemInfo systemInfo);
    void deleteSystemInfo(Integer id);
}
