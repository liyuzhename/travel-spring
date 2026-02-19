package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.FootprintRequest;
import org.example.dto.FootprintResponse;

public interface FootprintService {

    /** 添加足迹 */
    FootprintResponse addFootprint(Long userId, FootprintRequest request);

    /** 删除足迹（仅本人可删） */
    void deleteFootprint(Long userId, Long footprintId);

    /** 查询本人足迹列表（分页，含私密） */
    IPage<FootprintResponse> getMyFootprints(Long userId, int page, int size);

    /** 查询某用户公开足迹（分页，用于他人查看） */
    IPage<FootprintResponse> getPublicFootprints(Long targetUserId, int page, int size);
}
