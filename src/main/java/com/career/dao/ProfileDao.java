package com.career.dao;

import com.career.entity.Profile;

public interface ProfileDao {

    /** 查不到时返回 null */
    Profile findByUserId(int userId);

    /** 没有画像时新增，已有画像时更新 */
    int save(Profile profile);
}
