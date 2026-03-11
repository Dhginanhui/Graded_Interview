package com.interview.mapper;

import com.interview.entity.SystemInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SystemInfoMapper {
    int insert(SystemInfo systemInfo);
    int update(SystemInfo systemInfo);
    int delete(Integer id);
    List<SystemInfo> selectAll();
    SystemInfo selectById(Integer id);
}
