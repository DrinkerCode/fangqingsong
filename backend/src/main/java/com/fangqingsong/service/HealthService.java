package com.fangqingsong.service;

import com.fangqingsong.entity.HealthRecord;
import com.fangqingsong.mapper.HealthRecordMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;

import java.util.Date;
import java.util.List;

@Service
public class HealthService {

    @Resource
    private HealthRecordMapper healthRecordMapper;

    public HealthRecord uploadHealthData(Long userId, String type, Double value, Date recordDate) {
        HealthRecord record = new HealthRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setValue(value);
        record.setRecordDate(recordDate);
        record.setCreateTime(new Date());
        healthRecordMapper.insert(record);
        return record;
    }

    public List<HealthRecord> getHealthRecords(Long userId, String type, Date startDate, Date endDate) {
        return healthRecordMapper.findByUserIdAndType(userId, type, startDate, endDate);
    }

    public String decodeWeRunData(String encryptedData, String iv, String sessionKey) {
        // 这里需要实现微信运动数据的解密逻辑
        // 由于涉及到具体的加密算法，这里暂时返回模拟数据
        return "{\"stepInfoList\":[{\"timestamp\":1618003200,\"step\":10000}]}";
    }

}