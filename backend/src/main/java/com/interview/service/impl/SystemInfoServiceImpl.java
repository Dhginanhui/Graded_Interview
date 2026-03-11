package com.interview.service.impl;

import com.interview.entity.SystemInfo;
import com.interview.mapper.SystemInfoMapper;
import com.interview.service.SystemInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SystemInfoServiceImpl implements SystemInfoService {

    @Autowired
    private SystemInfoMapper systemInfoMapper;

    @Override
    public List<SystemInfo> getAllSystemInfos() {
        return systemInfoMapper.selectAll();
    }

    @Override
    public SystemInfo getSystemInfoById(Integer id) {
        return systemInfoMapper.selectById(id);
    }

    @Override
    public SystemInfo saveSystemInfo(SystemInfo systemInfo) {
        if (systemInfo.getId() == null) {
            systemInfoMapper.insert(systemInfo);
        } else {
            systemInfoMapper.update(systemInfo);
        }
        return systemInfo;
    }

    @Override
    public void deleteSystemInfo(Integer id) {
        systemInfoMapper.delete(id);
    }
}
