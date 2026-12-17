package com.fangqingsong.service;

import com.fangqingsong.entity.Pray;
import com.fangqingsong.mapper.PrayMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class PrayService {

    @Resource
    private PrayMapper prayMapper;

    public Pray createPrayRecord(Long userId, String content) {
        Pray pray = new Pray();
        pray.setUserId(userId);
        pray.setContent(content);
        pray.setCreateTime(new Date());
        prayMapper.insert(pray);
        return pray;
    }

    public List<Pray> getPrayRecords(Long userId) {
        return prayMapper.findByUserId(userId);
    }

    public Pray drawFortune(Long userId, String type) {
        String[] fortunes = {
            "大吉：今天是个好日子，一切顺利",
            "吉：今天运气不错，会有小惊喜",
            "中吉：今天平平淡淡，稳步前进",
            "小吉：今天有些小挑战，但能克服",
            "凶：今天要小心行事，避免麻烦"
        };
        Random random = new Random();
        String fortuneResult = fortunes[random.nextInt(fortunes.length)];

        Pray pray = new Pray();
        pray.setUserId(userId);
        pray.setContent("抽签");
        pray.setFortuneResult(fortuneResult);
        pray.setCreateTime(new Date());
        prayMapper.insert(pray);
        return pray;
    }

}