package com.career.dao;

import com.career.entity.Job;
import com.career.entity.JobQuery;
import com.career.entity.StatItem;

import java.util.List;

public interface JobDao {

    /** 按条件分页查询，offset 从 0 开始 */
    List<Job> findPage(JobQuery query, int offset, int size);

    int count(JobQuery query);

    Job findById(int id);

    /** 匹配算法的候选岗位：期望省份或“全国”的岗位；city 为空时返回全部岗位 */
    List<Job> findCandidates(String city);

    int insert(Job job);

    int update(Job job);

    int delete(int id);

    /** 所有出现过的省份，用于下拉框 */
    List<String> findAllAreas();

    /** 岗位数最多的若干个类别，用于下拉框和首页 */
    List<String> findTopCategories(int limit);

    /** 按某一列分组统计岗位数和平均薪资，column 只能是 area_name、degree_name、category */
    List<StatItem> countBy(String column, int limit);
}
