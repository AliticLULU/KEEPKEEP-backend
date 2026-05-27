package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.entity.LikeRecord;

public interface LikeRecordService extends IService<LikeRecord> {
    
    /**
     * 检查用户是否已点赞
     */
    boolean existsByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId);
    
    /**
     * 删除用户点赞记录
     */
    void removeByUserIdAndTargetTypeAndTargetId(Long userId, Integer targetType, Long targetId);
}
