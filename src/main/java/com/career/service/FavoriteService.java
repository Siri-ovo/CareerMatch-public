package com.career.service;

import com.career.dao.FavoriteDao;
import com.career.dao.impl.FavoriteDaoImpl;
import com.career.entity.Job;

import java.util.List;
import java.util.Set;

/** 收藏业务 */
public class FavoriteService {

    private final FavoriteDao favoriteDao = new FavoriteDaoImpl();

    /** 已收藏就取消，未收藏就收藏。返回操作后的状态：true 表示已收藏 */
    public boolean toggle(int userId, int jobId) {
        if (favoriteDao.exists(userId, jobId)) {
            favoriteDao.remove(userId, jobId);
            return false;
        }
        favoriteDao.add(userId, jobId);
        return true;
    }

    public boolean isFavorite(int userId, int jobId) {
        return favoriteDao.exists(userId, jobId);
    }

    public List<Job> findJobs(int userId) {
        return favoriteDao.findJobsByUser(userId);
    }

    public Set<Integer> findJobIds(int userId) {
        return favoriteDao.findJobIdsByUser(userId);
    }
}
