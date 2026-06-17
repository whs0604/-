package com.example.dao;

import com.example.bean.RecommendationLog;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 推荐记录数据访问对象
 */
public class RecommendationLogDAO {
    
    /**
     * 添加推荐记录
     */
    public boolean add(RecommendationLog log) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `recommendation_log` " +
                         "(`reader_id`, `book_id`, `recommend_type`, `score`, `reason`) " +
                         "VALUES (?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, log.getReaderId());
            ps.setInt(2, log.getBookId());
            ps.setString(3, log.getRecommendType());
            ps.setDouble(4, log.getScore());
            ps.setString(5, log.getReason());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 增加点击次数
     */
    public boolean incrementClickCount(Integer readerId, Integer bookId, String recommendType) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `recommendation_log` SET `click_count` = `click_count` + 1 " +
                         "WHERE `reader_id` = ? AND `book_id` = ? AND `recommend_type` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            ps.setString(3, recommendType);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 增加借阅次数
     */
    public boolean incrementBorrowCount(Integer readerId, Integer bookId, String recommendType) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `recommendation_log` SET `borrow_count` = `borrow_count` + 1 " +
                         "WHERE `reader_id` = ? AND `book_id` = ? AND `recommend_type` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            ps.setString(3, recommendType);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 获取读者的推荐记录
     */
    public List<RecommendationLog> getByReaderId(Integer readerId, int limit) {
        List<RecommendationLog> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `recommendation_log` " +
                         "WHERE `reader_id` = ? " +
                         "ORDER BY `create_time` DESC LIMIT ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractLog(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 获取读者的推荐统计
     */
    public List<RecommendationLog> getStatsByReaderId(Integer readerId) {
        List<RecommendationLog> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT `recommend_type`, SUM(`click_count`) as total_clicks, " +
                         "SUM(`borrow_count`) as total_borrows " +
                         "FROM `recommendation_log` WHERE `reader_id` = ? " +
                         "GROUP BY `recommend_type`";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                RecommendationLog log = new RecommendationLog();
                log.setRecommendType(rs.getString("recommend_type"));
                log.setClickCount(rs.getInt("total_clicks"));
                log.setLogBorrowCount(rs.getInt("total_borrows"));
                list.add(log);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 删除读者的所有推荐记录
     */
    public boolean deleteByReaderId(Integer readerId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM `recommendation_log` WHERE `reader_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 检查是否存在推荐记录
     */
    public boolean exists(Integer readerId, Integer bookId, String recommendType) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `recommendation_log` " +
                         "WHERE `reader_id` = ? AND `book_id` = ? AND `recommend_type` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            ps.setString(3, recommendType);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return false;
    }
    
    /**
     * 提取RecommendationLog对象
     */
    private RecommendationLog extractLog(ResultSet rs) throws Exception {
        RecommendationLog log = new RecommendationLog();
        log.setId(rs.getInt("id"));
        log.setReaderId(rs.getInt("reader_id"));
        log.setBookId(rs.getInt("book_id"));
        log.setRecommendType(rs.getString("recommend_type"));
        log.setScore(rs.getDouble("score"));
        log.setReason(rs.getString("reason"));
        log.setClickCount(rs.getInt("click_count"));
        log.setLogBorrowCount(rs.getInt("borrow_count"));
        log.setCreateTime(rs.getTimestamp("create_time"));
        log.setUpdateTime(rs.getTimestamp("update_time"));
        return log;
    }
}
