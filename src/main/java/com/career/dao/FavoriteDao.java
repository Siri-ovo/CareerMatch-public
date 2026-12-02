package com.career.dao;

import com.career.entity.Job;

import java.util.List;
import java.util.Set;

public interface FavoriteDao {

    int add(int userId, int jobId);

    int remove(int userId, int jobId);

    boolean exists(int userId, int jobId);

    /** 用户收藏的岗位，按收藏时间倒序 */
    List<Job> findJobsByUser(int userId);

    /** 用户收藏的岗位编号集合，列表页据此显示“已收藏” */
    Set<Integer> findJobIdsByUser(int userId);
}
