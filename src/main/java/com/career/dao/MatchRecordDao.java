package com.career.dao;

import com.career.entity.MatchRecord;

import java.util.List;

public interface MatchRecordDao {

    /** 批量保存同一次匹配的结果 */
    void insertBatch(List<MatchRecord> records);

    /** 用户的匹配批次号，按时间倒序 */
    List<String> findBatchNos(int userId);

    /** 某一次匹配的全部结果（带岗位信息），按总分倒序 */
    List<MatchRecord> findByBatch(int userId, String batchNo);

    int deleteBatch(int userId, String batchNo);
}
