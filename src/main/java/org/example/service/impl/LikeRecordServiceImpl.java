package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.entity.LikeRecord;
import org.example.mapper.LikeRecordMapper;
import org.example.service.LikeRecordService;
import org.springframework.stereotype.Service;

@Service
public class LikeRecordServiceImpl extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeRecordService {

    @Override
    public boolean existsByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId) {
        QueryWrapper<LikeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .eq("target_type", targetType)
                    .eq("target_id", targetId);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public void removeByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId) {
        QueryWrapper<LikeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .eq("target_type", targetType)
                    .eq("target_id", targetId);
        this.remove(queryWrapper);
    }
}
